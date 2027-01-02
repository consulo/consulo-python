// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions.convertToFString;

import com.jetbrains.python.PyNames;
import com.jetbrains.python.PyTokenTypes;
import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyBinaryExpression;
import com.jetbrains.python.psi.PyCallExpression;
import com.jetbrains.python.psi.PyFile;
import com.jetbrains.python.psi.PyReferenceExpression;
import com.jetbrains.python.psi.PyStringLiteralExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static com.jetbrains.python.impl.psi.PyUtil.as;

/**
 * @author Mikhail Golubev
 */
// TODO consulo: ModCommand API (PsiUpdateModCommandAction) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public final class PyConvertToFStringIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyConvertToFStringIntention";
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
        return PyLocalize.intentionPyConvertToFStringDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyConvertToFStringBefore(),
            PyLocalize.intentionPyConvertToFStringAfter()
        ));
    }

    public PyConvertToFStringIntention() {
    }


    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnConvertToFstringLiteral();
    }


    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        if (!(element.getContainingFile() instanceof PyFile) || LanguageLevel.forElement(element.getContainingFile()).isOlderThan(LanguageLevel.PYTHON36)) {
            return null;
        }

        BaseConvertToFStringProcessor processor = findSuitableProcessor(element);
        if (processor != null && processor.isRefactoringAvailable()) {
            return getName();
        }
        return null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement element) {
        BaseConvertToFStringProcessor processor = findSuitableProcessor(element);
        assert processor != null;
        processor.doRefactoring();
    }

    private static @Nullable BaseConvertToFStringProcessor findSuitableProcessor(PsiElement anchor) {
        PyBinaryExpression binaryExpr = PsiTreeUtil.getParentOfType(anchor, PyBinaryExpression.class);
        if (binaryExpr != null && binaryExpr.getOperator() == PyTokenTypes.PERC) {
            PyStringLiteralExpression pyString = as(binaryExpr.getLeftExpression(), PyStringLiteralExpression.class);
            if (pyString != null) {
                return new OldStyleConvertToFStringProcessor(pyString);
            }
        }

        PyCallExpression callExpr = PsiTreeUtil.getParentOfType(anchor, PyCallExpression.class);
        if (callExpr != null) {
            PyReferenceExpression callee = as(callExpr.getCallee(), PyReferenceExpression.class);
            if (callee != null && PyNames.FORMAT.equals(callee.getName())) {
                PyStringLiteralExpression pyString = as(callee.getQualifier(), PyStringLiteralExpression.class);
                if (pyString != null) {
                    return new NewStyleConvertToFStringProcessor(pyString);
                }
            }
        }
        return null;
    }
}

