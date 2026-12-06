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
package com.jetbrains.python.templateLanguages;

import consulo.annotation.access.RequiredReadAction;
import consulo.language.psi.path.FileReference;
import consulo.module.Module;
import consulo.document.util.TextRange;
import consulo.virtualFileSystem.VirtualFile;
import consulo.language.psi.PsiDirectory;
import consulo.language.psi.PsiFileSystemItem;
import consulo.language.psi.PsiManager;
import com.jetbrains.python.psi.PyStringLiteralExpression;
import com.jetbrains.python.psi.PyStringLiteralFileReferenceSet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author traff
 */
public class PyTemplateFileReferenceSet extends PyStringLiteralFileReferenceSet {
    public PyTemplateFileReferenceSet(PyStringLiteralExpression element) {
        super(element, false);
    }

    @Override
    @RequiredReadAction
    public Collection<PsiFileSystemItem> computeDefaultContexts() {
        List<PsiFileSystemItem> contexts = new ArrayList<>();
        if (getPathString().startsWith("/") || getPathString().startsWith("\\")) {
            return contexts;
        }
        Module module = getElement().getModule();
        if (module != null) {
            List<VirtualFile> templatesFolders = getRoots(module);
            for (VirtualFile folder : templatesFolders) {
                PsiDirectory directory = PsiManager.getInstance(module.getProject()).findDirectory(folder);
                if (directory != null) {
                    contexts.add(directory);
                }
            }
        }
        return contexts;
    }

    @Override
    @RequiredReadAction
    public String getSeparatorString() {
        return TemplateFileReferenceSet.detectSeparator(getElement()); //we need it not to change slashes during rebind
    }

    protected List<VirtualFile> getRoots(Module module) {
        return TemplatesService.getInstance(module).getTemplateFolders();
    }

    @Override
    public FileReference createFileReference(TextRange range, int index, String text) {
        return new TemplateFileReference(this, range, index, text);
    }
}
