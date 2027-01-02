// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PyTokenTypes;
import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyBinaryExpression;
import com.jetbrains.python.psi.PyElementGenerator;
import com.jetbrains.python.psi.PyElementType;
import com.jetbrains.python.psi.PyExpression;
import com.jetbrains.python.psi.PyPrefixExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;
import org.jspecify.annotations.Nullable;

import java.util.List;


// TODO consulo: ModCommand API (PsiUpdateModCommandAction) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public final class PyDemorganIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyDemorganIntention";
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
        return PyLocalize.intentionPyDemorganDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyDemorganBefore(),
            PyLocalize.intentionPyDemorganAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnNameDemorganLaw();
    }

    private static @Nullable PyBinaryExpression findElement(PsiElement leaf) {
        PsiElement current = leaf;
        while (current != null) {
            if (current instanceof PyBinaryExpression candidate) {
                return candidate;
            }
            if (current instanceof PsiFile) {
                return null;
            }
            current = current.getParent();
        }
        return null;
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement leaf) {
        PyBinaryExpression element = findElement(leaf);
        if (element == null) {
            return null;
        }
        LocalizeValue text = getPresentation(element);
        if (text == null) {
            return null;
        }
        return text;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement leaf) {
        Editor editor = context.editor();
        PyBinaryExpression element = findElement(leaf);
        if (element == null) {
            return;
        }
        invoke(element, editor);
    }


    private @Nullable LocalizeValue getPresentation(PyBinaryExpression element) {
        PyElementType op = element.getOperator();
        if (op == PyTokenTypes.AND_KEYWORD || op == PyTokenTypes.OR_KEYWORD) {
            return PyLocalize.intnNameDemorganLaw();
        }
        return null;
    }

    private void invoke(PyBinaryExpression element, Editor editor) {
        PyElementType op = element.getOperator();
        assert op != null;
        String converted = convertConjunctionExpression(element, op);
        replaceExpression(converted, element);
    }

    private static void replaceExpression(String newExpression, PyBinaryExpression expression) {
        PsiElement expressionToReplace = expression;
        String expString = "not(" + newExpression + ')';
        PsiElement parent = expression.getParent().getParent();
        if (isNegation(parent)) {
            expressionToReplace = parent;
            expString = newExpression;
        }
        PyElementGenerator generator = PyElementGenerator.getInstance(expression.getProject());
        PyExpression newCall = generator.createExpressionFromText(LanguageLevel.forElement(expression), expString);
        expressionToReplace.replace(newCall);
        // codeStyleManager = expression.getManager().getCodeStyleManager()
        // TODO codeStyleManager.reformat(insertedElement)
    }

    private static String convertConjunctionExpression(PyBinaryExpression exp, PyElementType tokenType) {
        PyExpression lhs = exp.getLeftExpression();
        String lhsText;
        String rhsText;
        if (isConjunctionExpression(lhs, tokenType)) {
            lhsText = convertConjunctionExpression((PyBinaryExpression)lhs, tokenType);
        }
        else {
            lhsText = convertLeafExpression(lhs);
        }

        PyExpression rhs = exp.getRightExpression();
        if (isConjunctionExpression(rhs, tokenType)) {
            rhsText = convertConjunctionExpression((PyBinaryExpression)rhs, tokenType);
        }
        else {
            rhsText = convertLeafExpression(rhs);
        }

        String flippedConjunction = (tokenType == PyTokenTypes.AND_KEYWORD) ? " or " : " and ";
        return lhsText + flippedConjunction + rhsText;
    }

    private static String convertLeafExpression(@Nullable PyExpression condition) {
        if (condition == null) {
            return "";
        }
        else if (isNegation(condition)) {
            PyExpression negated = getNegated(condition);
            if (negated == null) {
                return "";
            }
            return negated.getText();
        }
        else {
            if (condition instanceof PyBinaryExpression) {
                return "not(" + condition.getText() + ")";
            }
            return "not " + condition.getText();
        }
    }

    private static @Nullable PyExpression getNegated(PyExpression expression) {
        return ((PyPrefixExpression)expression).getOperand();  // TODO strip ()
    }

    private static boolean isConjunctionExpression(@Nullable PyExpression expression, PyElementType tokenType) {
        if (expression instanceof PyBinaryExpression) {
            PyElementType operator = ((PyBinaryExpression)expression).getOperator();
            return operator == tokenType;
        }
        return false;
    }

    private static boolean isNegation(@Nullable PsiElement expression) {
        if (!(expression instanceof PyPrefixExpression)) {
            return false;
        }
        PyElementType op = ((PyPrefixExpression)expression).getOperator();
        return op == PyTokenTypes.NOT_KEYWORD;
    }
}

