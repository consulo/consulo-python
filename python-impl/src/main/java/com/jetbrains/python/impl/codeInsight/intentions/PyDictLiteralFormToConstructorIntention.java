// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PyNames;
import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyCallExpression;
import com.jetbrains.python.psi.PyDictLiteralExpression;
import com.jetbrains.python.psi.PyElementGenerator;
import com.jetbrains.python.psi.PyExpression;
import com.jetbrains.python.psi.PyExpressionStatement;
import com.jetbrains.python.psi.PyKeyValueExpression;
import com.jetbrains.python.psi.PyStringLiteralExpression;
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
import consulo.util.lang.StringUtil;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * User: catherine
 * <p>
 * Intention to convert dict literal expression to dict constructor if the keys are all string constants on a literal dict.
 * For instance,
 * {} -> dict
 * {'a': 3, 'b': 5} -> dict(a=3, b=5)
 * {a: 3, b: 5} -> no transformation
 */
// TODO consulo: ModCommand API (PsiUpdateModCommandAction) missing, JB logic adapted to PsiElementBaseIntentionAction
@ExtensionImpl
public final class PyDictLiteralFormToConstructorIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "python.PyDictLiteralFormToConstructorIntention";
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
        return PyLocalize.intentionPyDictLiteralFormToConstructorDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyDictLiteralFormToConstructorBefore(),
            PyLocalize.intentionPyDictLiteralFormToConstructorAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnConvertDictLiteralToDictConstructor();
    }

    private static @Nullable PyDictLiteralExpression findElement(PsiElement leaf) {
        PsiElement current = leaf;
        while (current != null) {
            if (current instanceof PyDictLiteralExpression candidate) {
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
        PyDictLiteralExpression element = findElement(leaf);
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
        PyDictLiteralExpression element = findElement(leaf);
        if (element == null) {
            return;
        }
        invoke(element, editor);
    }

    private @Nullable LocalizeValue getPresentation(PyDictLiteralExpression element) {
        PyKeyValueExpression[] elements = element.getElements();
        for (PyKeyValueExpression expression : elements) {
            PyExpression key = expression.getKey();
            if (!(key instanceof PyStringLiteralExpression)) {
                return null;
            }
            String str = ((PyStringLiteralExpression)key).getStringValue();
            if (PyNames.isReserved(str)) {
                return null;
            }
            if (str.isEmpty() || Character.isDigit(str.charAt(0))) {

                return null;

            }
            if (!StringUtil.isJavaIdentifier(str)) {
                return null;
            }
        }
        return PyLocalize.intnConvertDictLiteralToDictConstructor();
    }

    private void invoke(PyDictLiteralExpression element, Editor editor) {
        PyElementGenerator elementGenerator = PyElementGenerator.getInstance(element.getProject());
        replaceDictLiteral(element, elementGenerator);
    }


    private static void replaceDictLiteral(PyDictLiteralExpression dictExpression, PyElementGenerator elementGenerator) {
        PyExpression[] argumentList = dictExpression.getElements();
        StringBuilder stringBuilder = new StringBuilder("dict(");
        int size = argumentList.length;
        for (int i = 0; i != size; ++i) {
            PyExpression argument = argumentList[i];
            if (argument instanceof PyKeyValueExpression) {
                PyExpression key = ((PyKeyValueExpression)argument).getKey();
                PyExpression value = ((PyKeyValueExpression)argument).getValue();
                if (key instanceof PyStringLiteralExpression && value != null) {
                    stringBuilder.append(((PyStringLiteralExpression)key).getStringValue());
                    stringBuilder.append("=");
                    stringBuilder.append(value.getText());
                    if (i != size - 1) {
                        stringBuilder.append(", ");
                    }
                }
            }
        }
        stringBuilder.append(")");
        PyCallExpression callExpression = (PyCallExpression)elementGenerator.createFromText(LanguageLevel.forElement(dictExpression),
                PyExpressionStatement.class,
                stringBuilder.toString()).getExpression();
        dictExpression.replace(callExpression);
    }
}

