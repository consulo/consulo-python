// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.impl.extensions.PsiFileSystemItemExtKt;
import com.jetbrains.python.psi.PyFile;
import com.jetbrains.python.psi.PyFromImportStatement;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFileSystemItem;
import consulo.language.psi.util.QualifiedName;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Converts location of 'from .three import foo' to absolute path, e.g. 'from one.two.three import foo'.
 *
 * @author Aleksei.Kniazev
 * @see PyRelativeToAbsoluteImportIntention
 */
@ExtensionImpl
public class PyRelativeToAbsoluteImportIntention extends PyConvertImportIntentionAction {
    @Override
    public String getId() {
        return "python.PyRelativeToAbsoluteImportIntention";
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
        return PyLocalize.intentionPyRelativeToAbsoluteImportDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyRelativeToAbsoluteImportBefore(),
            PyLocalize.intentionPyRelativeToAbsoluteImportAfter()
        ));
    }

    public PyRelativeToAbsoluteImportIntention() {
        super(PyLocalize.intnConvertRelativeToAbsolute());
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        if (!(element.getContainingFile() instanceof PyFile)) {
            return null;
        }
        PyFromImportStatement statement = findStatement(element);
        if (statement == null) {
            return null;
        }
        return statement.getRelativeLevel() > 0 ? getName() : null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement element) {
        PyFromImportStatement statement = findStatement(element);
        if (statement == null) {
            return;
        }
        PsiFileSystemItem source = statement.resolveImportSource();
        if (source == null) {
            return;
        }
        QualifiedName qName = PsiFileSystemItemExtKt.getQName(source);

        replaceImportStatement(statement, element.getContainingFile(), String.valueOf(qName));
    }
}
