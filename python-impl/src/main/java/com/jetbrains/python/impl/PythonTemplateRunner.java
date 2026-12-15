// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl;

import org.jspecify.annotations.Nullable;
import consulo.undoRedo.CommandProcessor;
import java.util.function.Consumer;
import java.util.concurrent.CompletableFuture;
import consulo.codeEditor.Editor;
import consulo.fileEditor.FileEditor;
import consulo.fileEditor.TextEditor;
import consulo.language.editor.template.Template;
import consulo.language.editor.template.TemplateBuilder;
import consulo.language.editor.template.TemplateManager;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.project.Project;
import consulo.virtualFileSystem.VirtualFile;

public final class PythonTemplateRunner {

    public static void runTemplate(PsiFile file, TemplateBuilder builder) {
        VirtualFile virtualFile = file.getVirtualFile();
        if (virtualFile == null) {
            return;
        }
        Project project = file.getProject();
        runInOpenedEditor(project, PythonUiService.getInstance().openTextEditorAsync(project, virtualFile), editor -> builder.run(editor, false));
    }

    /**
     * Runs the action in a write command of its own once the editor is opened. Does nothing when the editor was not opened.
     */
    public static void runInOpenedEditor(Project project, CompletableFuture<@Nullable Editor> opening, Consumer<Editor> action) {
        opening.whenCompleteAsync((editor, error) -> {
            if (error != null || editor == null || editor.isDisposed() || project.isDisposed()) {
                return;
            }
            CommandProcessor.getInstance().newCommand()
                .project(project)
                .inWriteAction()
                .run(() -> action.accept(editor));
        }, project.getUIAccess());
    }

    public static void runTemplateInSelectedEditor(Project project, PsiElement anchor, TemplateBuilder builder) {
        VirtualFile virtualFile = anchor.getContainingFile().getVirtualFile();
        if (virtualFile == null) {
            return;
        }
        FileEditor editor = PythonUiService.getInstance().getSelectedEditor(project, virtualFile);
        if (editor instanceof TextEditor te) {
            builder.run(te.getEditor(), false);
        }
        else {
            // TODO consulo: TemplateBuilder.runNonInteractively missing
            // builder.runNonInteractively(false);
        }
    }

    public static void runInlineTemplate(Project project,
                                         PsiElement element,
                                         TemplateBuilder builder, int offset) {
        VirtualFile virtualFile = element.getContainingFile().getVirtualFile();
        if (virtualFile == null) {
            return;
        }
        runInOpenedEditor(project, PythonUiService.getInstance().openTextEditorAsync(project, virtualFile, offset), editor -> {
            Template template = builder.buildInlineTemplate();
            TemplateManager.getInstance(project).startTemplate(editor, template);
        });
    }
}
