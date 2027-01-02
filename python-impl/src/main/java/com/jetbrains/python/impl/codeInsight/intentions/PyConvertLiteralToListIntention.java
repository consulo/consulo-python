// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.PyListLiteralExpression;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionExample;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;

import java.util.List;

/**
 * @author Mikhail Golubev
 */
@ExtensionImpl
public final class PyConvertLiteralToListIntention extends PyBaseConvertCollectionLiteralIntention {
    @Override
    public String getId() {
        return "python.PyConvertLiteralToListIntention";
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
        return PyLocalize.intentionPyConvertLiteralToListDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyConvertLiteralToListBefore(),
            PyLocalize.intentionPyConvertLiteralToListAfter()
        ));
    }

    public PyConvertLiteralToListIntention() {
        super(PyListLiteralExpression.class, "list", "[", "]");
    }
}
