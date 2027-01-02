// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.

package com.jetbrains.python.impl.codeInsight.intentions;


import consulo.codeEditor.Editor;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.SingleFixIntentionTool;
import consulo.language.psi.PsiFile;
import consulo.language.util.IncorrectOperationException;
import consulo.project.Project;

public abstract class PyBaseIntentionAction extends SingleFixIntentionTool {

    @Override
    protected void applyFix(IntentionContext context) {
        Project project = context.project();
        Editor editor = context.editor();
        PsiFile psiFile = context.file();
        doInvoke(project, editor, psiFile);
    }

    public abstract void doInvoke(Project project, Editor editor, PsiFile file) throws IncorrectOperationException;
}
