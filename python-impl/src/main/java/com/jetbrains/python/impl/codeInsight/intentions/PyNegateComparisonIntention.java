// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.impl.codeInsight.ConditionUtil;
import com.jetbrains.python.psi.PyBinaryExpression;
import com.jetbrains.python.psi.PyFile;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.util.lang.Pair;
import org.jspecify.annotations.Nullable;

import java.util.List;

// TODO consulo: ModCommand API (PsiUpdateModCommandAction) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public final class PyNegateComparisonIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyNegateComparisonIntention";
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
        return PyLocalize.intentionPyNegateComparisonDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyNegateComparisonBefore(),
            PyLocalize.intentionPyNegateComparisonAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnNameNegateComparison();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement leaf) {
        PyBinaryExpression element = PsiTreeUtil.getParentOfType(leaf, PyBinaryExpression.class, false);
        if (element == null) {
            return null;
        }
        LocalizeValue text = getPresentation(element);
        if (text == null) {
            return null;
        }
        return text;
    }

    private static @Nullable LocalizeValue getPresentation(PyBinaryExpression element) {
        if (!(element.getContainingFile() instanceof PyFile)) {
            return null;
        }

        Pair<String, String> negation = ConditionUtil.findComparisonNegationOperators(element);
        if (negation != null) {
            return PyLocalize.intnNegateComparison(negation.getFirst(), negation.getSecond());
        }
        return null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement leaf) {
        Project project = context.project();
        PyBinaryExpression element = PsiTreeUtil.getParentOfType(leaf, PyBinaryExpression.class, false);
        if (element == null) {
            return;
        }
        ConditionUtil.negateComparisonExpression(project, element.getContainingFile(), element);
    }
}
