/*
 * Copyright 2000-2013 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jetbrains.python.impl.packaging.setupPy;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.impl.packaging.PyPackageUtil;
import com.jetbrains.python.impl.psi.PyUtil;
import consulo.annotation.access.RequiredReadAction;
import consulo.application.ApplicationPropertiesComponent;
import consulo.dataContext.DataContext;
import consulo.fileTemplate.AttributesDefaults;
import consulo.fileTemplate.FileTemplate;
import consulo.fileTemplate.FileTemplateManager;
import consulo.ide.action.CreateFromTemplateActionBase;
import consulo.ide.util.BackgroundRead;
import consulo.language.editor.util.IdeView;
import consulo.language.psi.PsiDirectory;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiManager;
import consulo.localize.LocalizeValue;
import consulo.module.Module;
import consulo.module.content.ModuleRootManager;
import consulo.module.content.ProjectFileIndex;
import consulo.platform.Platform;
import consulo.project.Project;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.ex.action.AnActionEvent;
import consulo.ui.ex.action.AnActionWithAsyncUpdate;
import consulo.ui.ex.action.coroutine.ActionSafeReadLock;
import consulo.util.concurrent.coroutine.Coroutine;
import consulo.util.lang.Comparing;
import consulo.util.lang.StringUtil;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.util.VirtualFileUtil;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author yole
 */
public class CreateSetupPyAction extends CreateFromTemplateActionBase implements AnActionWithAsyncUpdate {
    private static final String AUTHOR_PROPERTY = "python.packaging.author";
    private static final String EMAIL_PROPERTY = "python.packaging.author.email";

    public CreateSetupPyAction() {
        super(LocalizeValue.localizeTODO("Create setup.py"), LocalizeValue.empty(), PythonFileType.INSTANCE.getIcon());
    }

    @Override
    @RequiredUIAccess
    protected CompletableFuture<FileTemplate> getTemplateAsync(Project project, PsiDirectory dir) {
        // to ensure changes are picked up, reload the template on every call (PY-6681)
        return CompletableFuture.completedFuture(FileTemplateManager.getDefaultInstance().getInternalTemplate("Setup Script"));
    }

    @Override
    public Coroutine<?, ?> updateAsync(AnActionEvent e) {
        return ActionSafeReadLock.run(e, presentation -> {
            // nothing to decide without the lock: the module is computed lazily (the visibility is never changed)
            presentation.setEnabled(true);
        }, presentation -> {
            Module module = e.getData(Module.KEY);
            e.getPresentation().setEnabled(module != null && PyPackageUtil.findSetupPy(module) == null);
        }).toCoroutine();
    }

    @Override
    @RequiredReadAction
    public AttributesDefaults getAttributesDefaults(DataContext dataContext) {
        Project project = dataContext.getData(Project.KEY);
        AttributesDefaults defaults = new AttributesDefaults("setup.py").withFixedName(true);
        if (project != null) {
            defaults.add("Package_name", project.getName());
            ApplicationPropertiesComponent properties = ApplicationPropertiesComponent.getInstance();
            defaults.add("Author", properties.getValue(AUTHOR_PROPERTY, Platform.current().user().name()));
            defaults.add("Author_Email", properties.getValue(EMAIL_PROPERTY, ""));
            defaults.addPredefined("PackageList", getPackageList(dataContext));
            defaults.addPredefined("PackageDirs", getPackageDirs(dataContext));
        }
        return defaults;
    }

    @RequiredReadAction
    private static String getPackageList(DataContext dataContext) {
        Module module = dataContext.getData(Module.KEY);
        if (module != null) {
            return "['" + StringUtil.join(PyPackageUtil.getPackageNames(module), "', '") + "']";
        }
        return "[]";
    }

    private static String getPackageDirs(DataContext dataContext) {
        Module module = dataContext.getData(Module.KEY);
        if (module != null) {
            VirtualFile[] sourceRoots = ModuleRootManager.getInstance(module).getSourceRoots();
            if (sourceRoots.length > 0) {
                for (VirtualFile sourceRoot : sourceRoots) {
                    // TODO notify if we have multiple source roots and can't build mapping automatically
                    VirtualFile contentRoot = ProjectFileIndex.getInstance(module.getProject()).getContentRootForFile(sourceRoot);
                    if (contentRoot != null && !Comparing.equal(contentRoot, sourceRoot)) {
                        String relativePath = VirtualFileUtil.getRelativePath(sourceRoot, contentRoot, '/');
                        return "\n    package_dir={'': '" + relativePath + "'},";
                    }
                }
            }
        }
        return "";
    }

    @Override
    @RequiredUIAccess
    protected CompletableFuture<@Nullable PsiDirectory> getTargetDirectoryAsync(DataContext dataContext, IdeView view) {
        Module module = dataContext.getData(Module.KEY);
        if (module == null) {
            return super.getTargetDirectoryAsync(dataContext, view);
        }
        return BackgroundRead.compute(module.getProject(), () -> findSourceRoot(module))
            .thenCompose(sourceRoot -> sourceRoot == null
                ? super.getTargetDirectoryAsync(dataContext, view)
                : CompletableFuture.completedFuture(sourceRoot));
    }

    @RequiredReadAction
    private static @Nullable PsiDirectory findSourceRoot(Module module) {
        Collection<VirtualFile> sourceRoots = PyUtil.getSourceRoots(module);
        return sourceRoots.isEmpty() ? null : PsiManager.getInstance(module.getProject()).findDirectory(sourceRoots.iterator().next());
    }

    @Override
    @RequiredUIAccess
    protected void elementCreated(PsiElement createdElement, Map<String, String> enteredAttributes) {
        ApplicationPropertiesComponent propertiesComponent = ApplicationPropertiesComponent.getInstance();
        String author = enteredAttributes.get("Author");
        if (author != null) {
            propertiesComponent.setValue(AUTHOR_PROPERTY, author);
        }
        String authorEmail = enteredAttributes.get("Author_Email");
        if (authorEmail != null) {
            propertiesComponent.setValue(EMAIL_PROPERTY, authorEmail);
        }
    }
}
