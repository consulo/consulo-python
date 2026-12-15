// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.rest.editor;

import consulo.fileEditor.FileEditorRequest;
import consulo.fileEditor.text.TextEditorRequest;
import consulo.util.concurrent.coroutine.Coroutine;
import consulo.application.concurrent.coroutine.ReadLock;
import org.jspecify.annotations.Nullable;
import com.jetbrains.rest.RestFileType;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.dumb.DumbAware;
import consulo.fileEditor.FileEditor;
import consulo.fileEditor.FileEditorPolicy;
import consulo.fileEditor.FileEditorProvider;
import consulo.fileEditor.TextEditor;
import consulo.fileEditor.TextEditorWithPreviewFactory;
import consulo.fileEditor.text.TextEditorProvider;
import consulo.project.Project;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.virtualFileSystem.VirtualFile;
import consulo.virtualFileSystem.fileType.FileTypeRegistry;
import jakarta.inject.Inject;

// TODO consulo: RestEditorProvider (JB base class from the ReST plugin) missing, its accept/getEditorTypeId are carried here
@ExtensionImpl
public class RestSplitEditorProvider implements FileEditorProvider<TextEditorRequest>, DumbAware {
  private final TextEditorWithPreviewFactory myTextEditorWithPreviewFactory;

  @Inject
  public RestSplitEditorProvider(TextEditorWithPreviewFactory textEditorWithPreviewFactory) {
    myTextEditorWithPreviewFactory = textEditorWithPreviewFactory;
  }

  // RestEditorProvider
  @Override
  @SuppressWarnings("NullAway")
  public Coroutine<FileEditorRequest<VirtualFile>, @Nullable TextEditorRequest> acceptAsync() {
    // the cheap check goes first and needs no lock, the document of the text half is loaded under read lock
    return FileEditorProvider.<FileEditorRequest<VirtualFile>>acceptIf(
        request -> FileTypeRegistry.getInstance().isFileOfType(request.file(), RestFileType.INSTANCE) ? request : null)
      .then(ReadLock.apply(TextEditorProvider::loadDocument));
  }

  @RequiredUIAccess
  @Override
  public FileEditor create(TextEditorRequest request) {
    TextEditor editor = (TextEditor)TextEditorProvider.getInstance().create(request);
    return myTextEditorWithPreviewFactory.create(editor, new RestPreviewFileEditor(request.file(), request.project()), "TextEditorWithPreview");
  }

  // RestEditorProvider
  @Override
  public String getEditorTypeId() {
    return "restructured-text-editor";
  }

  @Override
  public FileEditorPolicy getPolicy() {
    // TODO consulo: FileEditorPolicy.HIDE_OTHER_EDITORS missing
    return FileEditorPolicy.HIDE_DEFAULT_EDITOR;
  }
}
