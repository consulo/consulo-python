// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PySequenceExpression;
import com.jetbrains.python.psi.PySetLiteralExpression;
import com.jetbrains.python.psi.PyTargetExpression;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionExample;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;
import consulo.util.collection.ContainerUtil;

import java.util.List;

/**
 * @author Mikhail Golubev
 */
@ExtensionImpl
public final class PyConvertLiteralToSetIntention extends PyBaseConvertCollectionLiteralIntention {
    @Override
    public String getId() {
        return "python.PyConvertLiteralToSetIntention";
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
        return PyLocalize.intentionPyConvertLiteralToSetDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyConvertLiteralToSetBefore(),
            PyLocalize.intentionPyConvertLiteralToSetAfter()
        ));
    }

    public PyConvertLiteralToSetIntention() {
        super(PySetLiteralExpression.class, "set", "{", "}");
    }

    @Override
    protected boolean isAvailableForCollection(PySequenceExpression literal) {
        return !literal.isEmpty() && LanguageLevel.forElement(literal).isAtLeast(LanguageLevel.PYTHON27) && !isInTargetPosition(literal);
    }

    private static boolean isInTargetPosition(PySequenceExpression sequenceLiteral) {
        return ContainerUtil.exists(sequenceLiteral.getElements(), expression -> expression instanceof PyTargetExpression);
    }
}
