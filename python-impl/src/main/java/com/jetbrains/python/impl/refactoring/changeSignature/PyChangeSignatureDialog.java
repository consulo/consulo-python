/*
 * Copyright 2000-2013 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jetbrains.python.impl.refactoring.changeSignature;

import com.jetbrains.python.PyNames;
import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import com.jetbrains.python.ast.PyAstSingleStarParameter;
import com.jetbrains.python.ast.PyAstSlashParameter;
import com.jetbrains.python.impl.psi.impl.ParamHelper;
import com.jetbrains.python.impl.refactoring.introduce.IntroduceValidator;
import com.jetbrains.python.psi.LanguageLevel;
import com.jetbrains.python.psi.PyFunction;
import consulo.annotation.access.RequiredReadAction;
import consulo.configurable.ConfigurationException;
import consulo.language.editor.refactoring.BaseRefactoringProcessor;
import consulo.language.editor.refactoring.NamesValidator;
import consulo.language.editor.refactoring.changeSignature.CallerChooserBase;
import consulo.language.editor.refactoring.changeSignature.ChangeSignatureDialogBase;
import consulo.language.editor.refactoring.changeSignature.FormParameterRowEditor;
import consulo.language.editor.refactoring.changeSignature.MethodNodeBase;
import consulo.language.editor.refactoring.changeSignature.ParameterRowEditor;
import consulo.language.editor.refactoring.ui.ComboBoxVisibilityPanel;
import consulo.language.editor.ui.EditorBox;
import consulo.language.editor.ui.VisibilityPanelBase;
import consulo.language.file.LanguageFileType;
import consulo.language.psi.PsiCodeFragment;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.CheckBox;
import consulo.ui.Component;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.util.lang.StringUtil;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class PyChangeSignatureDialog
    extends ChangeSignatureDialogBase<PyParameterInfo, PyFunction, String, PyMethodDescriptor, PyParameterTableModelItem> {

    public PyChangeSignatureDialog(Project project, PyMethodDescriptor method) {
        super(project, method, false, method.getMethod().getContext());
    }

    @Override
    protected LanguageFileType getFileType() {
        return PythonFileType.INSTANCE;
    }

    @Override
    protected PyParameterTableModelItem createItem(@Nullable PyParameterInfo parameter) {
        PyParameterInfo info = parameter != null ? parameter : new PyParameterInfo(PyParameterInfo.NEW_PARAMETER);
        String defaultValue = StringUtil.notNullize(info.getDefaultValue());
        PsiCodeFragment defaultValueFragment = new PyExpressionCodeFragment(myProject, defaultValue, defaultValue);
        return new PyParameterTableModelItem(info, defaultValueFragment, defaultValueFragment, info.getDefaultInSignature());
    }

    @Override
    public BaseRefactoringProcessor createRefactoringProcessor() {
        List<PyParameterInfo> parameters = getParameters();
        return new PyChangeSignatureProcessor(
            myProject,
            myMethod.getMethod(),
            getMethodName(),
            parameters.toArray(new PyParameterInfo[parameters.size()])
        );
    }

    @Override
    protected @Nullable PsiCodeFragment createReturnTypeCodeFragment() {
        return null;
    }

    @Override
    protected @Nullable CallerChooserBase<PyFunction> createCallerChooser(
        LocalizeValue title,
        @Nullable MethodNodeBase<PyFunction> previousRoot,
        Consumer<Set<PyFunction>> callback
    ) {
        return null;
    }

    public boolean isNameValid(@Nullable String name, Project project) {
        NamesValidator validator = NamesValidator.forLanguage(PythonLanguage.getInstance());
        return name != null
            && validator.isIdentifier(name, project)
            && !validator.isKeyword(name, project);
    }

    @Override
    @RequiredUIAccess
    public void updateSignature() {
        super.updateSignature();
        validateButtons();
    }

    @Override
    @RequiredUIAccess
    protected void canRun() throws ConfigurationException {
        LocalizeValue message = validateAndCommitData();
        if (message != null) {
            throw new ConfigurationException(message);
        }
    }

    @Override
    @RequiredUIAccess
    public @Nullable LocalizeValue validateAndCommitData() {
        String functionName = getMethodName();
        if (!functionName.equals(myMethod.getName())) {
            boolean defined = IntroduceValidator.isDefinedInScope(functionName, myMethod.getMethod());
            if (defined) {
                return PyLocalize.refactoringChangeSignatureDialogValidationNameDefined();
            }
            if (!isNameValid(functionName, myProject)) {
                return PyLocalize.refactoringChangeSignatureDialogValidationFunctionName();
            }
        }
        List<PyParameterTableModelItem> parameters = getItems();
        Set<String> parameterNames = new HashSet<>();
        boolean hadPositionalContainer = false;
        boolean hadKeywordContainer = false;
        boolean hadDefaultValue = false;
        boolean hadSlash = false;
        boolean hadSingleStar = false;
        boolean hadParamsAfterSingleStar = false;
        LanguageLevel languageLevel = LanguageLevel.forElement(myMethod.getMethod());

        int parametersLength = parameters.size();

        for (int index = 0; index < parametersLength; index++) {
            PyParameterTableModelItem info = parameters.get(index);
            PyParameterInfo parameter = info.parameter;
            String defaultValue = getFragmentText(info.defaultValueCodeFragment);
            parameter.setDefaultValue(defaultValue);

            String name = parameter.getName();
            boolean isMarkerParameter = name.equals(PyAstSlashParameter.TEXT) || name.equals(PyAstSingleStarParameter.TEXT);
            if (!isMarkerParameter) {
                String nameWithoutStars = StringUtil.trimLeading(name, '*').trim();
                if (parameterNames.contains(nameWithoutStars)) {
                    return PyLocalize.annDuplicateParamName();
                }
                parameterNames.add(nameWithoutStars);
            }

            if (name.equals(PyAstSingleStarParameter.TEXT)) {
                if (hadSingleStar) {
                    return PyLocalize.refactoringChangeSignatureDialogValidationMultipleStar();
                }
                hadSingleStar = true;
                if (index == parametersLength - 1) {
                    return PyLocalize.annNamedParametersAfterStar();
                }
            }
            else if (name.equals(PyAstSlashParameter.TEXT)) {
                if (hadSlash) {
                    return PyLocalize.annMultipleSlash();
                }
                hadSlash = true;
                if (hadPositionalContainer || hadSingleStar) {
                    return PyLocalize.annSlashParamAfterVararg();
                }
                else if (hadKeywordContainer) {
                    return PyLocalize.annSlashParamAfterKeyword();
                }
                if (index == 0) {
                    return PyLocalize.annNamedParametersBeforeSlash();
                }
            }
            else if (name.startsWith(PyAstSingleStarParameter.TEXT) && !name.startsWith("**")) {
                if (hadKeywordContainer) {
                    return PyLocalize.annStarredParamAfterKwparam();
                }
                if (hadSingleStar || hadPositionalContainer) {
                    return PyLocalize.refactoringChangeSignatureDialogValidationMultipleStar();
                }
                if (!isNameValid(name.substring(1), myProject)) {
                    return PyLocalize.refactoringChangeSignatureDialogValidationParameterName();
                }
                hadPositionalContainer = true;
            }
            else if (name.startsWith("**")) {
                if (hadSingleStar && !hadParamsAfterSingleStar) {
                    return PyLocalize.annNamedParametersAfterStar();
                }
                if (hadKeywordContainer) {
                    return PyLocalize.refactoringChangeSignatureDialogValidationMultipleDoubleStar();
                }
                if (!isNameValid(name.substring(2), myProject)) {
                    return PyLocalize.refactoringChangeSignatureDialogValidationParameterName();
                }
                hadKeywordContainer = true;
            }
            else {
                if (!isNameValid(name, myProject)) {
                    return PyLocalize.refactoringChangeSignatureDialogValidationParameterName();
                }
                if (hadSingleStar) {
                    hadParamsAfterSingleStar = true;
                }
                if (hadPositionalContainer && languageLevel.isPython2()) {
                    return PyLocalize.annRegularParamAfterVararg();
                }
                else if (hadKeywordContainer) {
                    return PyLocalize.annRegularParamAfterKeyword();
                }
                if (!StringUtil.isEmptyOrSpaces(defaultValue) && parameter.getDefaultInSignature()) {
                    hadDefaultValue = true;
                }
                else {
                    if (hadDefaultValue && !hadSingleStar && (languageLevel.isPython2() || !hadPositionalContainer)) {
                        return PyLocalize.annNonDefaultParamAfterDefault();
                    }
                }
            }
            if (parameter.getOldIndex() < 0) {
                if (ParamHelper.couldHaveDefaultValue(name)) {
                    if (StringUtil.isEmpty(defaultValue)) {
                        return PyLocalize.refactoringChangeSignatureDialogValidationDefaultMissing();
                    }
                    if (StringUtil.isEmptyOrSpaces(name)) {
                        return PyLocalize.refactoringChangeSignatureDialogValidationParameterMissing();
                    }
                }
            }
            else if (myMethod.getParameters().get(parameter.getOldIndex()).getDefaultInSignature()
                && StringUtil.isEmptyOrSpaces(parameter.getDefaultValue())) {
                return PyLocalize.refactoringChangeSignatureDialogValidationDefaultMissing();
            }
        }

        return null;
    }

    @Override
    @RequiredUIAccess
    public @Nullable Component getPreferredFocusedComponent() {
        return myNameBox;
    }

    @Override
    @RequiredReadAction
    protected String calculateSignature() {
        StringBuilder builder = new StringBuilder();
        builder.append(getMethodName());
        builder.append("(");
        List<PyParameterTableModelItem> parameters = getItems();
        for (int i = 0; i != parameters.size(); ++i) {
            PyParameterTableModelItem parameterInfo = parameters.get(i);
            builder.append(parameterInfo.parameter.getName());
            String defaultValue = parameterInfo.defaultValueCodeFragment.getText().trim();
            if (!defaultValue.isEmpty() && parameterInfo.isDefaultInSignature()) {
                builder.append(" = ").append(defaultValue);
            }
            if (i != parameters.size() - 1) {
                builder.append(", ");
            }
        }
        builder.append(")");
        return builder.toString();
    }

    @Override
    @RequiredUIAccess
    protected VisibilityPanelBase<String> createVisibilityControl() {
        return new ComboBoxVisibilityPanel<>(new String[0], new LocalizeValue[0]);
    }

    @Override
    @RequiredUIAccess
    protected LocalizeValue getRowPresentation(PyParameterTableModelItem item) {
        String text = item.parameter.getName();
        String defaultCallValue = getFragmentText(item.defaultValueCodeFragment);
        String defaultValue = item.isDefaultInSignature() ? defaultCallValue : "";

        if (StringUtil.isNotEmpty(defaultValue)) {
            text += " = " + defaultValue;
        }

        if (StringUtil.isEmpty(defaultCallValue)) {
            return LocalizeValue.of(text);
        }
        return LocalizeValue.join(
            LocalizeValue.of(text),
            LocalizeValue.localizeTODO(" // default value = "),
            LocalizeValue.of(defaultCallValue)
        );
    }

    @Override
    @RequiredUIAccess
    protected ParameterRowEditor createRowEditor(PyParameterTableModelItem item) {
        FormParameterRowEditor editor = new FormParameterRowEditor(myProject);

        EditorBox nameBox = editor.addText(
            PyLocalize.refactoringChangeSignatureDialogNameLabel(),
            item.parameter.getName(),
            getFileType(),
            item.parameter::setName
        );

        EditorBox defaultValueBox = editor.addCodeFragment(
            PyLocalize.refactoringChangeSignatureDialogDefaultValueLabel(),
            item.defaultValueCodeFragment,
            getFileType()
        );
        editor.addCommitter(() -> item.parameter.setDefaultValue(getFragmentText(item.defaultValueCodeFragment)));

        CheckBox defaultInSignature = editor.addCheckBox(
            PyLocalize.refactoringChangeSignatureDialogDefaultValueCheckbox(),
            item.isDefaultInSignature(),
            item::setDefaultInSignature
        );

        String name = item.parameter.getName();
        boolean enabled = !name.startsWith("*") && !PyNames.CANONICAL_SELF.equals(name);
        defaultValueBox.setEnabled(enabled);
        defaultInSignature.setEnabled(enabled);

        nameBox.addValueListener(event -> {
            String value = event.getValue();
            boolean notStarred = value == null || !value.trim().startsWith("*");
            defaultValueBox.setEnabled(notStarred);
            defaultInSignature.setEnabled(notStarred);
        });

        editor.setPreferredFocusedComponent(nameBox);
        return editor;
    }

    @Override
    protected boolean mayPropagateParameters() {
        return false;
    }
}
