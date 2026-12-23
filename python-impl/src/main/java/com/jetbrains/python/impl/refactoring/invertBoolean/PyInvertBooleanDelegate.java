// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.refactoring.invertBoolean;

import com.jetbrains.python.PyNames;
import com.jetbrains.python.PyTokenTypes;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.impl.psi.impl.PyEvaluator;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyAssignmentStatement;
import com.jetbrains.python.psi.PyElementGenerator;
import com.jetbrains.python.psi.PyExpression;
import com.jetbrains.python.psi.PyImportStatementBase;
import com.jetbrains.python.psi.PyNamedParameter;
import com.jetbrains.python.psi.PyPrefixExpression;
import com.jetbrains.python.psi.PyReferenceExpression;
import com.jetbrains.python.psi.PyTargetExpression;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.Editor;
import consulo.language.Language;
import consulo.language.editor.refactoring.invertBoolean.InvertBooleanDelegate;
import consulo.language.editor.refactoring.rename.RenameProcessor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiReference;
import consulo.language.psi.PsiUtilCore;
import consulo.language.psi.search.ReferencesSearch;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.module.content.ProjectRootManager;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

@ExtensionImpl
public final class PyInvertBooleanDelegate extends InvertBooleanDelegate {
    @Override
    public Language getLanguage() {
        return PythonLanguage.getInstance();
    }

    @Override
    @RequiredReadAction
    public boolean isVisibleOnElement(PsiElement element) {
        PsiFile containingFile = element.getContainingFile();
        VirtualFile virtualFile = containingFile != null ? containingFile.getVirtualFile() : null;
        if (virtualFile != null && ProjectRootManager.getInstance(element.getProject()).getFileIndex().isInLibraryClasses(virtualFile)) {
            return false;
        }
        if (element instanceof PyTargetExpression || element instanceof PyNamedParameter) {
            return true;
        }
        return isBooleanLiteral(element.getParent());
    }

    @Override
    @RequiredReadAction
    public boolean isAvailableOnElement(PsiElement element) {
        VirtualFile virtualFile = PsiUtilCore.getVirtualFile(element);
        if (virtualFile != null && ProjectRootManager.getInstance(element.getProject()).getFileIndex().isInLibraryClasses(virtualFile)) {
            return false;
        }
        if (element instanceof PyTargetExpression) {
            PyAssignmentStatement assignmentStatement = PsiTreeUtil.getParentOfType(element, PyAssignmentStatement.class);
            if (assignmentStatement != null) {
                PyExpression assignedValue = assignmentStatement.getAssignedValue();
                if (assignedValue == null) {
                    return false;
                }
                return isBooleanLiteral(assignedValue);
            }
        }
        if (element instanceof PyNamedParameter namedParameter) {
            PyExpression defaultValue = namedParameter.getDefaultValue();
            if (defaultValue != null && isBooleanLiteral(defaultValue)) {
                return true;
            }
        }
        return isBooleanLiteral(element.getParent());
    }

    @Override
    @RequiredReadAction
    public CompletableFuture<@Nullable PsiElement> adjustElementAsync(PsiElement element, Project project, @Nullable Editor editor) {
        PyAssignmentStatement assignmentStatement = PsiTreeUtil.getParentOfType(element, PyAssignmentStatement.class);
        if (assignmentStatement != null) {
            return CompletableFuture.completedFuture(assignmentStatement.getTargets()[0]);
        }
        else if (element instanceof PyNamedParameter) {
            return CompletableFuture.completedFuture(element);
        }
        return CompletableFuture.completedFuture(null);
    }

    @Override
    @RequiredReadAction
    public void collectRefElements(
        PsiElement psiElement,
        @Nullable RenameProcessor renameProcessor,
        String newName,
        Collection<? super PsiElement> elementsToInvert
    ) {
        Collection<PsiReference> refs = ReferencesSearch.search(psiElement).findAll();

        for (PsiReference ref : refs) {
            PsiElement refElement = ref.getElement();
            if (!collectElementsToInvert(psiElement, refElement, elementsToInvert)) {
                collectForeignElementsToInvert(psiElement, refElement, PythonLanguage.getInstance(), elementsToInvert);
            }
        }
    }

    @Override
    @RequiredReadAction
    public @Nullable PsiElement getElementToInvert(PsiElement namedElement, PsiElement element) {
        if (element instanceof PyTargetExpression target) {
            PyAssignmentStatement parent = PsiTreeUtil.getParentOfType(target, PyAssignmentStatement.class);
            if (parent != null && parent.getTargets().length == 1) {
                PyExpression value = parent.getAssignedValue();
                if (value != null) {
                    return value;
                }
            }
        }
        else if (element.getParent() instanceof PyPrefixExpression) {
            return element.getParent();
        }
        else if (element instanceof PyReferenceExpression) {
            return element;
        }
        return null;
    }

    @Override
    @RequiredWriteAction
    public void invertElementInitializer(PsiElement psiElement) {
        if (psiElement instanceof PyNamedParameter namedParameter) {
            PyExpression defaultValue = namedParameter.getDefaultValue();
            if (defaultValue != null) {
                replaceWithNegatedExpression(defaultValue);
            }
        }
    }

    @Override
    @RequiredWriteAction
    public void replaceWithNegatedExpression(PsiElement expression) {
        if (PsiTreeUtil.getParentOfType(expression, PyImportStatementBase.class, false) == null) {
            PyExpression replacement = invertExpression(expression);
            expression.replace(replacement);
        }
    }

    @RequiredReadAction
    private static PyExpression invertExpression(PsiElement expression) {
        PyElementGenerator elementGenerator = PyElementGenerator.getInstance(expression.getProject());
        Boolean booleanValue = PyEvaluator.getBooleanLiteralValue(expression);
        if (booleanValue != null) {
            String value = booleanValue ? PyNames.FALSE : PyNames.TRUE;
            return elementGenerator.createExpressionFromText(LanguageLevel.forElement(expression), value);
        }
        else if (expression instanceof PyPrefixExpression prefixExpression) {
            if (prefixExpression.getOperator() == PyTokenTypes.NOT_KEYWORD) {
                PyExpression operand = prefixExpression.getOperand();
                if (operand != null) {
                    return elementGenerator.createExpressionFromText(LanguageLevel.forElement(expression), operand.getText());
                }
            }
        }
        return elementGenerator.createExpressionFromText(LanguageLevel.forElement(expression), "not " + expression.getText());
    }

    private static boolean isBooleanLiteral(@Nullable PsiElement element) {
        return element != null && PyEvaluator.getBooleanLiteralValue(element) != null;
    }
}
