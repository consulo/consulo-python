// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.PyFormattedStringElement;
import com.jetbrains.python.psi.PyStringElement;
import com.jetbrains.python.psi.PyStringLiteralExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.document.util.TextRange;
import consulo.language.Language;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.ex.awt.CopyPasteManager;
import consulo.util.lang.Pair;
import org.jspecify.annotations.Nullable;

import java.awt.datatransfer.StringSelection;
import java.util.List;

// TODO consulo: ModCommand API (PsiBasedModCommandAction, ModCommand.copyToClipboard) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public class PyCopyStringLiteralToClipboardIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyCopyStringLiteralToClipboardIntention";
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
        return PyLocalize.intentionPyCopyStringLiteralToClipboardDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyCopyStringLiteralToClipboardBefore(),
            PyLocalize.intentionPyCopyStringLiteralToClipboardAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnNameCopyStringToClipboard();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        return PsiTreeUtil.getParentOfType(element, PyStringLiteralExpression.class, false) != null ? getName() : null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement element) {
        PyStringLiteralExpression expression = PsiTreeUtil.getParentOfType(element, PyStringLiteralExpression.class, false);
        if (expression == null) {
            return;
        }
        CopyPasteManager.getInstance().setContents(new StringSelection(buildStringText(expression)));
    }

    @Override
    public boolean startInWriteAction() {
        return false;
    }

    private static String buildStringText(PyStringLiteralExpression expression) {
        if (!expression.isInterpolated()) {
            return expression.getStringValue();
        }
        StringBuilder builder = new StringBuilder();
        for (PyStringElement element : expression.getStringElements()) {
            if (element instanceof PyFormattedStringElement formattedStringElement) {
                List<TextRange> literalRanges = formattedStringElement.getLiteralPartRanges();
                for (Pair<TextRange, String> fragment : formattedStringElement.getDecodedFragments()) {
                    TextRange range = fragment.getFirst();
                    if (literalRanges.stream().anyMatch(it -> it.containsRange(range.getStartOffset(), range.getEndOffset()))) {
                        builder.append(fragment.getSecond());
                    }
                    else {
                        builder.append('?');
                    }
                }
            }
            else {
                for (Pair<TextRange, String> fragment : element.getDecodedFragments()) {
                    builder.append(fragment.getSecond());
                }
            }
        }
        return builder.toString();
    }
}
