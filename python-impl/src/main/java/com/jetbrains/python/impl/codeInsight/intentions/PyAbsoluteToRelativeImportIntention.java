// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.impl.codeInsight.imports.PyRelativeImportData;
import com.jetbrains.python.impl.psi.resolve.QualifiedNameFinder;
import com.jetbrains.python.psi.PyFile;
import com.jetbrains.python.psi.PyFromImportStatement;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.QualifiedName;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyLocalize;
import consulo.util.lang.Comparing;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Converts location of 'from one.two.three import foo' to the one relative to the current file, e.g. 'from .three import foo'.
 *
 * @author Aleksei.Kniazev
 * @see PyRelativeToAbsoluteImportIntention
 */
@ExtensionImpl
public class PyAbsoluteToRelativeImportIntention extends PyConvertImportIntentionAction {
    @Override
    public String getId() {
        return "python.PyAbsoluteToRelativeImportIntention";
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
        return PyLocalize.intentionPyAbsoluteToRelativeImportDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyAbsoluteToRelativeImportBefore(),
            PyLocalize.intentionPyAbsoluteToRelativeImportAfter()
        ));
    }

    public PyAbsoluteToRelativeImportIntention() {
        super(PyLocalize.intnConvertAbsoluteToRelative());
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        PsiFile file = element.getContainingFile();
        if (!(file instanceof PyFile)) {
            return null;
        }
        PyFromImportStatement statement = findStatement(element);
        if (statement == null) {
            return null;
        }
        if (statement.getRelativeLevel() != 0) {
            return null;
        }

        QualifiedName targetPath = statement.getImportSourceQName();
        if (targetPath == null) {
            return null;
        }
        QualifiedName filePath = QualifiedNameFinder.findCanonicalImportPath(file, null);
        if (filePath == null) {
            return null;
        }
        return Comparing.equal(targetPath.getFirstComponent(), filePath.getFirstComponent()) ? getName() : null;
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement element) {
        PyFromImportStatement statement = findStatement(element);
        if (statement == null) {
            return;
        }
        QualifiedName targetPath = statement.getImportSourceQName();
        if (targetPath == null) {
            return;
        }
        PsiFile file = element.getContainingFile();
        PyRelativeImportData importData = PyRelativeImportData.fromString(targetPath.toString(), (PyFile) file);
        if (importData == null) {
            return;
        }

        replaceImportStatement(statement, file, importData.getLocationWithDots());
    }
}
