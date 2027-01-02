// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.impl.psi.PyUtil;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyDocStringOwner;
import com.jetbrains.python.psi.PyFormattedStringElement;
import com.jetbrains.python.psi.PyStringLiteralExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.document.Document;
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

/**
 * Intention to convert between f-strings and t-strings (PEP-750)
 */
// TODO consulo: ModCommand API (PsiUpdateModCommandAction) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public class PyFStringToTStringIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyFStringToTStringIntention";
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
        return PyLocalize.intentionPyFStringToTStringDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyFStringToTStringBefore(),
            PyLocalize.intentionPyFStringToTStringAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnNameConvertBetweenFStringTString();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        PyFormattedStringElement stringElement = PsiTreeUtil.getParentOfType(element, PyFormattedStringElement.class, false);
        if (stringElement == null) {
            return null;
        }
        LocalizeValue text = getPresentation(stringElement);
        if (text == null) {
            return null;
        }
        return text;
    }

    private static @Nullable LocalizeValue getPresentation(PyFormattedStringElement stringElement) {
        if (LanguageLevel.forElement(stringElement).isOlderThan(LanguageLevel.PYTHON314)) {
            return null;
        }

        if (!(stringElement.getParent() instanceof PyStringLiteralExpression stringLiteral)) {
            return null;
        }
        PyDocStringOwner docStringOwner = PsiTreeUtil.getParentOfType(stringLiteral, PyDocStringOwner.class);
        if (docStringOwner != null && docStringOwner.getDocStringExpression() == stringLiteral) {
            return null;
        }

        if (stringElement.isFormatted()) {
            return PyLocalize.intnConvertFStringToTString();
        }
        else if (stringElement.isTemplate()) {
            return PyLocalize.intnConvertTStringToFString();
        }
        return null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement element) {
        PyFormattedStringElement stringElement = PsiTreeUtil.getParentOfType(element, PyFormattedStringElement.class, false);
        if (stringElement == null) {
            return;
        }
        int prefixOffset = stringElement.getTextOffset();
        String oldPrefix = stringElement.getPrefix();
        String newPrefix;
        if (oldPrefix.contains("f") || oldPrefix.contains("F")) {
            newPrefix = oldPrefix.replace("f", "t").replace("F", "T");
        }
        else if (oldPrefix.contains("t") || oldPrefix.contains("T")) {
            newPrefix = oldPrefix.replace("t", "f").replace("T", "F");
        }
        else {
            return;
        }
        PyUtil.updateDocumentUnblockedAndCommitted(stringElement, (Document document) -> {
            document.replaceString(prefixOffset, prefixOffset + oldPrefix.length(), newPrefix);
        });
    }
}
