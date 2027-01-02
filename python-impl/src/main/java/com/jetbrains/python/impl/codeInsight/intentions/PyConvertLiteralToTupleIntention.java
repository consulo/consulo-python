// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PyTokenTypes;
import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.psi.PyElementGenerator;
import com.jetbrains.python.psi.PyExpression;
import com.jetbrains.python.psi.PySequenceExpression;
import com.jetbrains.python.psi.PyTupleExpression;
import com.jetbrains.python.psi.impl.PyPsiUtils;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;

import java.util.List;

/**
 * @author Mikhail Golubev
 */
@ExtensionImpl
public final class PyConvertLiteralToTupleIntention extends PyBaseConvertCollectionLiteralIntention {
    @Override
    public String getId() {
        return "python.PyConvertLiteralToTupleIntention";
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
        return PyLocalize.intentionPyConvertLiteralToTupleDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyConvertLiteralToTupleBefore(),
            PyLocalize.intentionPyConvertLiteralToTupleAfter()
        ));
    }

    public PyConvertLiteralToTupleIntention() {
        super(PyTupleExpression.class, "tuple", "(", ")");
    }

    @Override
    protected PsiElement prepareOriginalElementCopy(PsiElement copy) {
        PySequenceExpression sequenceExpression = unwrapCollection(copy);
        PyExpression[] elements = sequenceExpression.getElements();
        if (elements.length == 1) {
            PyExpression onlyElement = elements[0];
            PsiElement next = PyPsiUtils.getNextNonCommentSibling(onlyElement, true);
            if (next != null && next.getNode().getElementType() != PyTokenTypes.COMMA) {
                PyElementGenerator generator = PyElementGenerator.getInstance(copy.getProject());
                ASTNode anchor = onlyElement.getNode().getTreeNext();
                sequenceExpression.getNode().addChild(generator.createComma(), anchor);
            }
        }
        return copy;
    }
}
