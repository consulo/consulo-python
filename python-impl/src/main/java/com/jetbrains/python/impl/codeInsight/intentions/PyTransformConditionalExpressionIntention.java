// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyAssignmentStatement;
import com.jetbrains.python.psi.PyConditionalExpression;
import com.jetbrains.python.psi.PyElementGenerator;
import com.jetbrains.python.psi.PyExpression;
import com.jetbrains.python.psi.PyFile;
import com.jetbrains.python.psi.PyIfStatement;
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

/**
 * User: catherine
 * Intention to transform conditional expression into if/else statement
 * For instance,
 *
 * x = a if cond else b
 *
 * into:
 *
 * if cond:
 *    x = a
 * else:
 *    x = b
 */
// TODO consulo: ModCommand API (PsiUpdateModCommandAction) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public final class PyTransformConditionalExpressionIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyTransformConditionalExpressionIntention";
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
        return PyLocalize.intentionPyTransformConditionalExpressionDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyTransformConditionalExpressionBefore(),
            PyLocalize.intentionPyTransformConditionalExpressionAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnTransformIntoIfElseStatement();
    }

    private static @Nullable PyAssignmentStatement findElement(PsiElement leaf) {
        PsiElement current = leaf;
        while (current != null) {
            if (current instanceof PyAssignmentStatement candidate) {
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
        PyAssignmentStatement element = findElement(leaf);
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
        PyAssignmentStatement element = findElement(leaf);
        if (element == null) {
            return;
        }
        invoke(element, editor);
    }



    private void invoke(PyAssignmentStatement element, Editor editor) {
        PyExpression assignedValue = element.getAssignedValue();
        if (assignedValue instanceof PyConditionalExpression expression) {
            PyExpression condition = expression.getCondition();
            PyExpression falsePart = expression.getFalsePart();
            if (condition != null && falsePart != null) {
                String truePartText = expression.getTruePart().getText();
                PyExpression leftHandSideExpression = element.getLeftHandSideExpression();
                if (leftHandSideExpression != null) {
                    String targetText = leftHandSideExpression.getText();
                    PyElementGenerator elementGenerator = PyElementGenerator.getInstance(element.getProject());
                    String text = "if " + condition.getText() + ":\n\t" + targetText + " = " + truePartText
                                                            + "\nelse:\n\t" + targetText + " = " + falsePart.getText();
                    PyIfStatement ifStatement =
                            elementGenerator.createFromText(LanguageLevel.forElement(expression), PyIfStatement.class, text);
                    element.replace(ifStatement);
                }
            }
        }
    }

    private @Nullable LocalizeValue getPresentation(PyAssignmentStatement element) {
        PsiFile file = element.getContainingFile();
        if (!(file instanceof PyFile)) {
            return null;
        }

        if (element.getAssignedValue() instanceof PyConditionalExpression) {
            return PyLocalize.intnTransformIntoIfElseStatement();
        }
        return null;
    }
}

