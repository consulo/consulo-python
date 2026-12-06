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

import com.jetbrains.python.PythonStringUtil;
import consulo.annotation.access.RequiredReadAction;
import consulo.document.util.TextRange;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFileSystemItem;
import consulo.language.psi.PsiManager;
import consulo.language.psi.PsiReferenceProvider;
import consulo.language.psi.path.FileReference;
import consulo.language.psi.path.FileReferenceSet;
import consulo.module.Module;
import consulo.platform.Platform;
import consulo.util.lang.Pair;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author traff
 */
public class TemplateFileReferenceSet extends FileReferenceSet {
    private final String mySeparatorString;

    @RequiredReadAction
    public TemplateFileReferenceSet(PsiElement element, @Nullable PsiReferenceProvider provider) {
        this(str(element), element, provider);
    }

    @RequiredReadAction
    public TemplateFileReferenceSet(String text, PsiElement element, @Nullable PsiReferenceProvider provider) {
        super(text, element, detectShift(element, text), provider, Platform.current().fs().isCaseSensitive());
        mySeparatorString = detectSeparator(element);
        reparse();
    }

    @RequiredReadAction
    private static String str(PsiElement element) {
        return PythonStringUtil.stripQuotesAroundValue(element.getText());
    }

    @RequiredReadAction
    public static int detectShift(PsiElement element, String text) {
        String elementText = element.getText();
        int from = 0;
        Pair<String, String> quotes = PythonStringUtil.getQuotes(elementText);
        if (quotes != null) {
            from = quotes.first.length();
        }

        return elementText.indexOf(text, from);
    }

    @RequiredReadAction
    public static String detectSeparator(PsiElement element) {
        String winSeparator;
        if (PythonStringUtil.isRawString(element.getText())) {
            winSeparator = "\\";
        }
        else {
            winSeparator = "\\\\";
        }
        return str(element).contains(winSeparator) ? winSeparator : "/";
    }

    @Override
    public String getSeparatorString() {
        return mySeparatorString == null ? super.getSeparatorString() : mySeparatorString;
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
                PsiFileSystemItem directory = getPsiDirectory(module, folder);
                if (directory != null) {
                    contexts.add(directory);
                }
            }
        }
        return contexts;
    }

    @RequiredReadAction
    protected PsiFileSystemItem getPsiDirectory(Module module, VirtualFile folder) {
        return PsiManager.getInstance(module.getProject()).findDirectory(folder);
    }

    protected List<VirtualFile> getRoots(Module module) {
        return TemplatesService.getInstance(module).getTemplateFolders();
    }

    @Override
    public FileReference createFileReference(TextRange range, int index, String text) {
        return new TemplateFileReference(this, range, index, text);
    }
}
