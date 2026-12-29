// Copyright 2000-2021 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.jetbrains.python.impl.codeInsight;

import com.jetbrains.python.codeInsight.PyCodeInsightSettings;
import consulo.annotation.component.ExtensionImpl;
import consulo.configurable.ApplicationConfigurable;
import consulo.configurable.SimpleConfigurableByProperties;
import consulo.disposer.Disposable;
import consulo.localize.LocalizeValue;
import consulo.python.impl.localize.PyCodeInsightLocalize;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.CheckBox;
import consulo.ui.Component;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.layout.VerticalLayout;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import org.jspecify.annotations.Nullable;

@ExtensionImpl
public class PySmartKeysOptions extends SimpleConfigurableByProperties implements ApplicationConfigurable {
    private final Provider<PyCodeInsightSettings> mySettings;

    @Inject
    public PySmartKeysOptions(Provider<PyCodeInsightSettings> settings) {
        mySettings = settings;
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PyCodeInsightLocalize.configurablePysmartkeysoptionsDisplayName();
    }

    @Override
    public String getId() {
        return "editor.preferences.pyOptions";
    }

    @Override
    public @Nullable String getParentId() {
        return "editor.preferences.smartKeys";
    }

    @Override
    public @Nullable String getHelpTopic() {
        return "reference.settings.editor.smart.keys.python";
    }

    @Override
    @RequiredUIAccess
    protected Component createLayout(PropertyBuilder propertyBuilder, Disposable uiDisposable) {
        PyCodeInsightSettings settings = mySettings.get();

        VerticalLayout layout = VerticalLayout.create();

        CheckBox parenthesiseBox = CheckBox.create(PyCodeInsightLocalize.smartkeysWrapInParenthesesInsteadOfBackslash());
        propertyBuilder.add(
            parenthesiseBox,
            () -> settings.PARENTHESISE_ON_ENTER,
            value -> settings.PARENTHESISE_ON_ENTER = value
        );
        layout.add(parenthesiseBox);

        CheckBox insertSelfBox = CheckBox.create(PyLocalize.smartkeysInsertSelfInMethod());
        propertyBuilder.add(
            insertSelfBox,
            () -> settings.INSERT_SELF_FOR_METHODS,
            value -> settings.INSERT_SELF_FOR_METHODS = value
        );
        layout.add(insertSelfBox);

        CheckBox insertTypeBox = CheckBox.create(PyLocalize.smartkeysInsertTypePlaceholderInDocstringStub());
        propertyBuilder.add(
            insertTypeBox,
            () -> settings.INSERT_TYPE_DOCSTUB,
            value -> settings.INSERT_TYPE_DOCSTUB = value
        );
        layout.add(insertTypeBox);

        return layout;
    }
}
