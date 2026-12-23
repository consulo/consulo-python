// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.refactoring;

import com.jetbrains.python.impl.refactoring.introduce.IntroduceOperation;
import com.jetbrains.python.impl.refactoring.introduce.IntroduceValidator;
import com.jetbrains.python.impl.refactoring.introduce.PyIntroduceHandlerUi;
import com.jetbrains.python.psi.PyExpression;
import com.jetbrains.python.psi.PyFunction;
import com.jetbrains.python.impl.refactoring.inline.PyInlineFunctionDialog;
import com.jetbrains.python.impl.codeInsight.codeFragment.PyCodeFragment;
import com.jetbrains.python.impl.refactoring.extractmethod.PyExtractMethodSettings;
import consulo.annotation.component.ServiceImpl;
import consulo.codeEditor.Editor;
import consulo.language.editor.refactoring.extractMethod.ExtractMethodDecorator;
import consulo.language.editor.refactoring.extractMethod.ExtractMethodValidator;
import consulo.language.editor.refactoring.introduce.IntroduceTargetChooser;
import consulo.language.editor.refactoring.introduce.inplace.OccurrencesChooser;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiReference;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.virtualFileSystem.fileType.FileType;
import jakarta.inject.Singleton;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@ServiceImpl
@Singleton
public final class PyRefactoringUiServiceImpl extends PyRefactoringUiService {
    @Override
    public void showIntroduceTargetChooser(
        IntroduceOperation operation,
        Editor editor,
        List<PyExpression> expressions,
        Consumer<? super IntroduceOperation> callback
    ) {
        IntroduceTargetChooser.showChooser(editor, expressions, pyExpression -> {
            operation.setElement(pyExpression);
            callback.accept(operation);
        }, pyExpression -> pyExpression.getText());
    }

    @Override
    public void showOccurrencesChooser(IntroduceOperation operation, Editor editor, Consumer<? super IntroduceOperation> callback) {
        OccurrencesChooser.simpleChooser(editor).showChooser(operation.getElement(), operation.getOccurrences(), replaceChoice -> {
            operation.setReplaceAll(replaceChoice == OccurrencesChooser.ReplaceChoice.ALL);
            callback.accept(operation);
        });
    }

    @Override
    public void performIntroduceWithDialog(
        IntroduceOperation operation,
        LocalizeValue dialogTitle,
        IntroduceValidator validator,
        String id,
        Consumer<? super IntroduceOperation> performRefactoringCallback
    ) {
        PyIntroduceHandlerUi.performIntroduceWithDialog(operation, dialogTitle, validator, id, performRefactoringCallback);
    }

    @Override
    public void performInplaceIntroduceVariable(IntroduceOperation operation, PsiElement statement) {
        PyIntroduceHandlerUi.performInplaceIntroduceVariable(operation, statement);
    }

    @Override
    @RequiredUIAccess
    public CompletableFuture<@Nullable PyExtractMethodSettings> showExtractMethodDialog(
        Project project,
        String defaultName,
        PyCodeFragment fragment,
        Object[] visibilityVariants,
        ExtractMethodValidator validator,
        ExtractMethodDecorator<Object> decorator,
        FileType type,
        String helpId
    ) {
        PyExtractMethodDialog dialog = new PyExtractMethodDialog(project, defaultName, fragment, visibilityVariants, validator, decorator, type) {
            @Override
            public String getHelpId() {
                return helpId;
            }
        };
        return dialog.showAsync().thenApply(ok -> ok ? dialog.getExtractMethodSettings() : null);
    }

    @Override
    @RequiredUIAccess
    public void showPyInlineFunctionDialog(Project project, Editor editor, PyFunction function, @Nullable PsiReference reference) {
        new PyInlineFunctionDialog(project, editor, function, reference).showAsync();
    }
}
