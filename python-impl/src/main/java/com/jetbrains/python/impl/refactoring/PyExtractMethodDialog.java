// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.refactoring;

import com.jetbrains.python.impl.codeInsight.codeFragment.PyCodeFragment;
import com.jetbrains.python.impl.refactoring.extractmethod.PyExtractMethodSettings;
import com.jetbrains.python.impl.refactoring.extractmethod.PyExtractMethodUtil;
import com.jetbrains.python.impl.refactoring.extractmethod.PyVariableData;
import consulo.disposer.Disposable;
import consulo.language.editor.refactoring.extractMethod.AbstractExtractMethodDialog;
import consulo.language.editor.refactoring.extractMethod.AbstractVariableData;
import consulo.language.editor.refactoring.extractMethod.ExtractMethodDecorator;
import consulo.language.editor.refactoring.extractMethod.ExtractMethodValidator;
import consulo.language.editor.ui.EditorBox;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.CheckBox;
import consulo.ui.Component;
import consulo.ui.Table;
import consulo.ui.TableItemEditor;
import consulo.ui.TextBox;
import consulo.ui.ValueComponent;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.ex.action.AnAction;
import consulo.ui.ex.dialog.DialogValue;
import consulo.ui.ex.dialog.action.DialogOkAction;
import consulo.ui.layout.DockLayout;
import consulo.virtualFileSystem.fileType.FileType;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class PyExtractMethodDialog extends AbstractExtractMethodDialog<Object> {
    private @Nullable CheckBox myAddTypeAnnotationsCheckbox;

    public PyExtractMethodDialog(
        Project project,
        String defaultName,
        PyCodeFragment fragment,
        Object[] visibilityVariants,
        ExtractMethodValidator validator,
        ExtractMethodDecorator<Object> decorator,
        FileType type
    ) {
        super(project, defaultName, fragment, visibilityVariants, validator, decorator, type);
    }

    @Override
    @RequiredUIAccess
    public Component createCenterComponent(Disposable uiDisposable) {
        // created first: the signature preview of the base panel already reads it
        CheckBox addTypeAnnotations =
            CheckBox.create(PyLocalize.refactoringExtractMethodAddTypeAnnotations(), PyExtractMethodUtil.getAddTypeAnnotations(myProject));
        addTypeAnnotations.addValueListener(event -> updateSignature());
        myAddTypeAnnotationsCheckbox = addTypeAnnotations;

        DockLayout wrapper = DockLayout.create();
        wrapper.center(super.createCenterComponent(uiDisposable));
        wrapper.bottom(addTypeAnnotations);
        return wrapper;
    }

    @Override
    @RequiredUIAccess
    public boolean canHandle(AnAction action, @Nullable DialogValue value) {
        if (!super.canHandle(action, value)) {
            return false;
        }
        if (action instanceof DialogOkAction) {
            PyExtractMethodUtil.setAddTypeAnnotations(myProject, isAddTypeAnnotations());
        }
        return true;
    }

    private boolean isAddTypeAnnotations() {
        CheckBox checkBox = myAddTypeAnnotationsCheckbox;
        return checkBox == null ? PyExtractMethodUtil.getAddTypeAnnotations(myProject) : checkBox.getValueOrError();
    }

    public PyExtractMethodSettings getExtractMethodSettings() {
        PyCodeFragment fragment = (PyCodeFragment) myFragment;
        return new PyExtractMethodSettings(
            getMethodName(),
            getAbstractVariableData(),
            fragment.getOutputType(),
            fragment.getOutputTypes(),
            isAddTypeAnnotations()
        );
    }

    @Override
    protected PyVariableData[] innerCreateVariableDataByNames(List<String> args) {
        PyCodeFragment fragment = (PyCodeFragment) myFragment;
        PyVariableData[] datas = new PyVariableData[args.size()];
        for (int i = 0; i < args.size(); i++) {
            PyVariableData data = new PyVariableData();
            String name = args.get(i);
            data.originalName = name;
            data.name = name;
            data.passAsParameter = true;
            data.typeName = fragment.getInputTypeName(name);
            data.type = fragment.getInputType(name);
            datas[i] = data;
        }
        return datas;
    }

    @Override
    @RequiredUIAccess
    protected void addParameterColumns(Table<AbstractVariableData> table) {
        super.addParameterColumns(table);

        table.addColumn(PyLocalize.refactoringExtractMethodTitleType(), data -> data instanceof PyVariableData pyData ? pyData.getTypeName() : null)
            .setEditor(new TableItemEditor<>() {
                @Override
                @RequiredUIAccess
                public ValueComponent<String> createComponent(AbstractVariableData data) {
                    return TextBox.create(data instanceof PyVariableData pyData ? pyData.getTypeName() : null);
                }

                @Override
                @RequiredUIAccess
                public void commit(AbstractVariableData data, @Nullable String value) {
                    if (data instanceof PyVariableData pyData && value != null && !Objects.equals(pyData.getTypeName(), value)) {
                        pyData.typeName = value;
                        // a type typed by hand is not imported
                        pyData.type = null;
                    }
                    parametersChanged(data);
                }
            });
    }

    @Override
    @RequiredUIAccess
    protected void updateSignature() {
        EditorBox signatureBox = mySignatureBox;
        if (signatureBox != null) {
            signatureBox.setValue(myDecorator.createMethodSignature(getExtractMethodSettings()));
        }
    }

    @Override
    public PyVariableData[] getAbstractVariableData() {
        return (PyVariableData[]) myVariableData;
    }
}
