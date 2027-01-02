// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.validation;

import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.validation.PyAnnotationHolder;
import com.jetbrains.python.validation.PyAnnotatorBase;
import consulo.document.util.TextRange;
import consulo.language.editor.annotation.AnnotationBuilder;
import consulo.language.editor.annotation.HighlightSeverity;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.editor.inspection.ProblemHighlightType;
import consulo.language.editor.inspection.scheme.InspectionManager;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;

import java.util.List;

public class UnsupportedFeatures extends PyAnnotatorBase {
    @Override
    protected void annotate(PsiElement element, PyAnnotationHolder holder) {
        element.accept(new MyVisitor(holder, List.of(LanguageLevel.forElement(element))));
    }

    private static class MyVisitor extends PyCompatibilityVisitor {
        private final PyAnnotationHolder myHolder;

        private MyVisitor(PyAnnotationHolder holder, List<LanguageLevel> versionsToProcess) {
            super(versionsToProcess);
            myHolder = holder;
        }

        @Override
        protected void registerProblem(PsiElement node,
                                       TextRange range,
                                       String message,
                                       boolean asError,
                                       LocalQuickFix... fixes) {
            if (range.isEmpty()) {
                return;
            }

            HighlightSeverity severity = asError ? HighlightSeverity.ERROR : HighlightSeverity.WARNING;
            if (fixes.length > 0) {
                AnnotationBuilder annotationBuilder = myHolder.newAnnotation(severity, message).range(range);
                for (LocalQuickFix fix : fixes) {
                    if (fix != null) {
                        annotationBuilder = annotationBuilder.newLocalQuickFix(fix, createDescriptor(node, message, fix)).registerFix();
                    }
                }
                annotationBuilder.create();
            }
            else {
                myHolder.newAnnotation(severity, message).range(range).create();
            }
        }

        private static ProblemDescriptor createDescriptor(PsiElement node, String message, LocalQuickFix fix) {
            return InspectionManager.getInstance(node.getProject()).newProblemDescriptor(LocalizeValue.of(message))
                .range(node)
                .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                .onTheFly()
                .withFix(fix)
                .create();
        }
    }
}
