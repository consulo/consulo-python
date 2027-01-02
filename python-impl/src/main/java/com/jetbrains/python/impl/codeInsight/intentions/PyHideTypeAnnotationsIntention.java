// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.impl.psi.PyUtil;
import com.jetbrains.python.psi.PyAnnotation;
import com.jetbrains.python.psi.PyFile;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.codeEditor.FoldRegion;
import consulo.document.Document;
import consulo.language.Language;
import consulo.language.editor.TargetElementUtil;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Folds type annotations in Python code
 */
@ExtensionImpl
public class PyHideTypeAnnotationsIntention extends PyBaseIntentionAction {
    @Override
    public String getId() {
        return "python.PyHideTypeAnnotationsIntention";
    }

    @Override
    public Language getLanguage() {
        return PythonLanguage.INSTANCE;
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[0];
    }

    @Override
    public LocalizeValue getDescription() {
        return PyLocalize.intentionPyHideTypeAnnotationsDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyHideTypeAnnotationsBefore(),
            PyLocalize.intentionPyHideTypeAnnotationsAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnNameHideTypeAnnotations();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context) {
        Editor editor = context.editor();
        PsiFile psiFile = context.file();
        if (!(psiFile instanceof PyFile)) {
            return null;
        }
        if (editor == null) {
            return null;
        }
        Document document = editor.getDocument();
        int offset = TargetElementUtil.adjustOffset(psiFile, document, editor.getCaretModel().getOffset());
        PsiElement element = PyUtil.findNonWhitespaceAtOffset(psiFile, offset);
        PyAnnotation annotation = PsiTreeUtil.getParentOfType(element, PyAnnotation.class);
        return annotation != null
            ? PyLocalize.intnHideTypeAnnotations()
            : null;
    }

    @Override
    public void doInvoke(Project project, Editor editor, PsiFile file) {
        FoldRegion[] allRegions = editor.getFoldingModel().getAllFoldRegions();
        List<FoldRegion> result = new ArrayList<>();
        for (FoldRegion region : allRegions) {
            if (region.getGroup() != null && region.getGroup().toString().equals("Python type annotation")) {
                result.add(region);
            }
        }

        editor.getFoldingModel().runBatchFoldingOperation(() -> {
            for (FoldRegion region : result) {
                region.setExpanded(false);
            }
        });
    }

    @Override
    public boolean startInWriteAction() {
        return false;
    }
}
