// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.codeInsight.intentions;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.documentation.PyDocumentationSettings;
import com.jetbrains.python.documentation.docstrings.DocStringFormat;
import com.jetbrains.python.documentation.docstrings.DocStringParser;
import com.jetbrains.python.impl.PythonUiService;
import com.jetbrains.python.impl.documentation.docstrings.PyDocstringGenerator;
import com.jetbrains.python.impl.documentation.doctest.PyDoctestFile;
import com.jetbrains.python.impl.inspections.quickfix.DocstringQuickFix;
import com.jetbrains.python.impl.psi.PyUtil;
import com.jetbrains.python.psi.*;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.Language;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.editor.intention.preview.IntentionPreviewInfo;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import consulo.localize.LocalizeValue;
import consulo.module.Module;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.util.collection.ArrayUtil;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Intention to add documentation string for function (with checked format).
 *
 * @author catherine
 */
@ExtensionImpl
public final class PyGenerateDocstringIntention extends PyBaseIntentionAction {
    @Override
    public String getId() {
        return "python.PyGenerateDocstringIntention";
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
        return PyLocalize.intentionPyGenerateDocstringDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            PythonFileType.INSTANCE,
            PyLocalize.intentionPyGenerateDocstringBefore(),
            PyLocalize.intentionPyGenerateDocstringAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return PyLocalize.intnNameInsertDocstringStub();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context) {
        Editor editor = context.editor();
        PsiFile file = context.file();
        if (!(file instanceof PyFile) || file instanceof PyDoctestFile) {
            return null;
        }
        PsiElement elementAt = PyUtil.findNonWhitespaceAtOffset(file, editor.getCaretModel().getOffset());
        if (elementAt == null) {
            return null;
        }
        PyFunction function = PsiTreeUtil.getParentOfType(elementAt, PyFunction.class);
        PyStatementList statementList = PsiTreeUtil.getParentOfType(elementAt, PyStatementList.class, false, PyFunction.class);
        if (function == null || statementList != null) {
            return null;
        }
        if (!elementAt.equals(function.getNameNode())) {
            return null;
        }
        return getTextFor(function);
    }

    private static @Nullable LocalizeValue getTextFor(PyFunction function) {
        if (function.getDocStringValue() == null) {
            return PyLocalize.intnInsertDocstringStub();
        }
        return PyDocstringGenerator.forDocStringOwner(function).withInferredParameters(false).hasParametersToAdd()
            ? PyLocalize.intnAddParametersToDocstring()
            : null;
    }

    @Override
    @RequiredReadAction
    public void doInvoke(Project project, Editor editor, PsiFile file) throws IncorrectOperationException {
        PsiElement elementAt = PyUtil.findNonWhitespaceAtOffset(file, editor.getCaretModel().getOffset());
        PyFunction function = PsiTreeUtil.getParentOfType(elementAt, PyFunction.class);

        if (function == null) {
            return;
        }

        generateDocstring(function, editor);
    }

    public static void generateDocstring(PyDocStringOwner docStringOwner, @Nullable Editor editor) {
        if (!ensureNotPlainDocstringFormat(docStringOwner)) {
            return;
        }
        DocstringQuickFix.doGenerateDocstring(docStringOwner, editor);
    }

    /**
     * Checks that docstring format is set either via element module's {@link com.jetbrains.python.PyNames#DOCFORMAT} attribute or
     * in module settings. If none of them applies, show standard choose dialog, asking user to pick one and updates module settings
     * accordingly.
     *
     * @param anchor PSI element that will be used to locate containing file and project module
     * @return false if no structured docstring format was specified initially and user didn't select any, true otherwise
     */
    public static boolean ensureNotPlainDocstringFormat(PsiElement anchor) {
        Module module = DocStringParser.getModuleForElement(anchor);
        if (module == null) {
            return false;
        }

        return ensureNotPlainDocstringFormatForFile(anchor.getContainingFile(), module);
    }

    private static boolean ensureNotPlainDocstringFormatForFile(PsiFile file, Module module) {
        PyDocumentationSettings settings = PyDocumentationSettings.getInstance(module);
        if (settings.isPlain(file)) {
            List<String> values = DocStringFormat.ALL_NAMES_BUT_PLAIN;
            int i = PythonUiService.getInstance().showChooseDialog(null, null,
                PyLocalize.pythonDocstringFormat().get(),
                PyLocalize.pythonDocstringSelectType().get(),
                ArrayUtil.toStringArray(values), values.get(0), null);
            if (i < 0) {
                return false;
            }
            // TODO consulo: SideEffectGuard missing - JB: SideEffectGuard.checkSideEffectAllowed(SideEffectGuard.EffectType.SETTINGS)
            settings.setFormat(DocStringFormat.fromNameOrPlain(values.get(i)));
        }
        return true;
    }

    @Override
    @RequiredReadAction
    protected IntentionPreviewInfo generatePreview(IntentionContext previewContext) {
        // with the plain format the intention asks for another one and changes the settings
        Module module = DocStringParser.getModuleForElement(previewContext.file());
        if (module == null || PyDocumentationSettings.getInstance(module).isPlain(previewContext.file())) {
            return IntentionPreviewInfo.EMPTY;
        }
        return super.generatePreview(previewContext);
    }
}
