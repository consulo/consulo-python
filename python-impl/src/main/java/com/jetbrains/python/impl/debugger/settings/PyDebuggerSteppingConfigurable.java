// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.debugger.settings;

import consulo.configurable.Configurable;
import consulo.configurable.ConfigurationException;
import consulo.configurable.SimpleConfigurableByProperties;
import consulo.disposer.Disposable;
import consulo.localize.LocalizeValue;
import consulo.platform.base.icon.PlatformIconGroup;
import consulo.platform.base.localize.CommonLocalize;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.CheckBox;
import consulo.ui.Component;
import consulo.ui.ComponentItemRenderer;
import consulo.ui.InputBoxBuilder;
import consulo.ui.InputValidators;
import consulo.ui.PseudoComponent;
import consulo.ui.Table;
import consulo.ui.TableItemEditor;
import consulo.ui.TextBox;
import consulo.ui.ValueComponent;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.ex.action.AnActionEvent;
import consulo.ui.ex.action.AnActionWithSyncUpdate;
import consulo.ui.ex.action.DumbAwareAction;
import consulo.ui.ex.toolbar.AddAction;
import consulo.ui.ex.toolbar.EditAction;
import consulo.ui.ex.toolbar.ToolbarDecoratorBuilderFactory;
import consulo.ui.layout.DockLayout;
import consulo.ui.layout.VerticalLayout;
import consulo.ui.model.FlatDataModel;
import consulo.ui.model.MutableFlatDataModel;
import consulo.util.lang.StringUtil;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PyDebuggerSteppingConfigurable extends SimpleConfigurableByProperties implements Configurable {
    private static final String ID = "python.debug.configurable";

    private final PyDebuggerSettings mySettings;

    private @Nullable CheckBox myFiltersEnabledBox;
    private @Nullable FilterTable myFilterTable;

    public PyDebuggerSteppingConfigurable(PyDebuggerSettings settings) {
        mySettings = settings;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public LocalizeValue getDisplayName() {
        return PyLocalize.python();
    }

    @Override
    public @Nullable String getHelpTopic() {
        return ID;
    }

    @Override
    @RequiredUIAccess
    protected Component createLayout(PropertyBuilder propertyBuilder, Disposable uiDisposable) {
        VerticalLayout options = VerticalLayout.create();

        CheckBox smartStepIntoBox = CheckBox.create(PyLocalize.formDebuggerSteppingAlwaysDoSmartStepInto());
        propertyBuilder.add(smartStepIntoBox, mySettings::isAlwaysDoSmartStepInto, mySettings::setAlwaysDoSmartStepIntoEnabled);
        options.add(smartStepIntoBox);

        CheckBox librariesFilterBox = CheckBox.create(PyLocalize.formDebuggerSteppingCheckboxTextDoNotStepIntoLibraryScripts());
        propertyBuilder.add(librariesFilterBox, mySettings::isLibrariesFilterEnabled, mySettings::setLibrariesFilterEnabled);
        options.add(librariesFilterBox);

        CheckBox filtersEnabledBox = CheckBox.create(PyLocalize.formDebuggerSteppingDoNotStepIntoScripts());
        propertyBuilder.add(filtersEnabledBox, mySettings::isSteppingFiltersEnabled, mySettings::setSteppingFiltersEnabled);
        options.add(filtersEnabledBox);

        FilterTable filterTable = new FilterTable();
        filtersEnabledBox.addValueListener(event -> filterTable.setEnabled(Boolean.TRUE.equals(event.getValue())));

        myFiltersEnabledBox = filtersEnabledBox;
        myFilterTable = filterTable;

        return DockLayout.create()
            .top(options)
            .center(filterTable.getComponent());
    }

    @Override
    @RequiredUIAccess
    protected boolean isModified(LayoutWrapper component) {
        FilterTable table = myFilterTable;
        return super.isModified(component)
            || table != null && !table.getFilters().equals(withoutEmptyFilters(mySettings.getSteppingFilters()));
    }

    @Override
    @RequiredUIAccess
    protected void reset(LayoutWrapper component) {
        super.reset(component);

        FilterTable table = myFilterTable;
        CheckBox filtersEnabledBox = myFiltersEnabledBox;
        if (table != null && filtersEnabledBox != null) {
            table.setFilters(mySettings.getSteppingFilters());
            table.setEnabled(Boolean.TRUE.equals(filtersEnabledBox.getValue()));
        }
    }

    @Override
    @RequiredUIAccess
    protected void apply(LayoutWrapper component) throws ConfigurationException {
        super.apply(component);

        FilterTable table = myFilterTable;
        if (table != null) {
            table.stopEditing();
            mySettings.setSteppingFilters(table.getFilters());
        }
    }

    @Override
    @RequiredUIAccess
    protected void disposeUIResources(LayoutWrapper component) {
        super.disposeUIResources(component);

        myFiltersEnabledBox = null;
        myFilterTable = null;
    }

    /**
     * An empty pattern would match the project folder itself, so a row without a pattern is not a filter.
     */
    private static List<PySteppingFilter> withoutEmptyFilters(List<PySteppingFilter> filters) {
        List<PySteppingFilter> result = new ArrayList<>();
        for (PySteppingFilter filter : filters) {
            if (!StringUtil.isEmptyOrSpaces(filter.getFilter())) {
                result.add(filter);
            }
        }
        return result;
    }

    /**
     * Patterns of the scripts which are not stepped into, each of them can be turned off.
     */
    private static class FilterTable implements PseudoComponent {
        private static final int ENABLED_COLUMN_WIDTH = 32;
        private static final int PATTERN_LENGTH = 40;

        /**
         * A row of the table. Equal filters are different rows.
         */
        private static class Row {
            private boolean myEnabled;
            private String myPattern;

            private Row(boolean enabled, String pattern) {
                myEnabled = enabled;
                myPattern = pattern;
            }
        }

        private final MutableFlatDataModel<Row> myRows = FlatDataModel.of(List.of());
        private final Table<Row> myTable;
        private final Component myComponent;

        // read by the update of an action, which is not on the ui thread
        private volatile boolean myEnabled = true;
        private volatile boolean myHasSelection;

        @RequiredUIAccess
        private FilterTable() {
            myTable = Table.create(myRows);
            myTable.setShowHeader(false);
            myTable.setAllowMultipleSelect(true);
            myTable.setSpeedSearchConverter(row -> row.myPattern);
            myTable.addSelectListener(event -> myHasSelection = !myTable.getSelectedItems().isEmpty());

            myTable.addColumn(LocalizeValue.empty(), (Row row) -> row.myEnabled)
                .setWidth(ENABLED_COLUMN_WIDTH)
                .setResizable(false)
                .setRenderer(ComponentItemRenderer.reusable(
                    () -> CheckBox.create(LocalizeValue.empty()),
                    (checkBox, item) -> checkBox.setValue(Boolean.TRUE.equals(item.getValue()))
                ))
                .setEditor(new EnabledEditor());
            myTable.addColumn(LocalizeValue.empty(), (Row row) -> row.myPattern)
                .setEditor(new PatternEditor());

            myComponent = ToolbarDecoratorBuilderFactory.getInstance()
                .create(myTable)
                .addOrReplaceAction(new AddAction<Row>() {
                    @Override
                    @RequiredUIAccess
                    protected void doAdd(AnActionEvent e) {
                        enterPattern("", pattern -> addRow(new Row(true, pattern)));
                    }
                })
                .addOrReplaceAction(new EditAction<Row>() {
                    @Override
                    @RequiredUIAccess
                    protected void doEdit(Row row, AnActionEvent e) {
                        myTable.stopEditing();
                        enterPattern(row.myPattern, pattern -> {
                            row.myPattern = pattern;
                            myRows.update(row);
                        });
                    }
                })
                .addExtraAction(new CopyFiltersAction())
                .build();
        }

        @Override
        @RequiredUIAccess
        public Component getComponent() {
            return myComponent;
        }

        @RequiredUIAccess
        private void setEnabled(boolean enabled) {
            if (!enabled) {
                myTable.stopEditing();
            }
            myEnabled = enabled;
            myTable.setEnabled(enabled);
        }

        @RequiredUIAccess
        private void stopEditing() {
            myTable.stopEditing();
        }

        @RequiredUIAccess
        private void setFilters(List<PySteppingFilter> filters) {
            List<Row> rows = new ArrayList<>();
            for (PySteppingFilter filter : filters) {
                rows.add(new Row(filter.isEnabled(), filter.getFilter()));
            }
            myRows.replaceAll(rows);
        }

        private List<PySteppingFilter> getFilters() {
            List<PySteppingFilter> filters = new ArrayList<>();
            for (Row row : myRows) {
                filters.add(new PySteppingFilter(row.myEnabled, row.myPattern));
            }
            return withoutEmptyFilters(filters);
        }

        @RequiredUIAccess
        private void addRow(Row row) {
            myRows.add(row);
            myTable.deselectAll();
            myTable.select(row);
            myTable.scrollTo(row);
        }

        @RequiredUIAccess
        private void enterPattern(String pattern, @RequiredUIAccess Consumer<String> consumer) {
            InputBoxBuilder.text()
                .title(PyLocalize.debuggerSteppingFilter())
                .text(PyLocalize.debuggerSteppingFilterSpecifyPattern())
                .setupComponent(textBox -> textBox.setVisibleLength(PATTERN_LENGTH))
                .value(pattern)
                .validator(InputValidators.nonEmpty(PyLocalize.debuggerSteppingFilterEmpty()))
                .showAsync(myTable)
                .whenComplete((value, error) -> {
                    if (error == null && value != null) {
                        consumer.accept(value);
                    }
                });
        }

        private static class EnabledEditor implements TableItemEditor<Row, Boolean> {
            @Override
            @RequiredUIAccess
            public ValueComponent<Boolean> createComponent(Row row) {
                return CheckBox.create(LocalizeValue.empty(), row.myEnabled);
            }

            @Override
            @RequiredUIAccess
            public void commit(Row row, @Nullable Boolean value) {
                row.myEnabled = Boolean.TRUE.equals(value);
            }
        }

        private static class PatternEditor implements TableItemEditor<Row, String> {
            @Override
            @RequiredUIAccess
            public ValueComponent<String> createComponent(Row row) {
                return TextBox.create(row.myPattern);
            }

            @Override
            @RequiredUIAccess
            public void commit(Row row, @Nullable String value) {
                row.myPattern = StringUtil.notNullize(value);
            }
        }

        private class CopyFiltersAction extends DumbAwareAction implements AnActionWithSyncUpdate {
            private CopyFiltersAction() {
                super(CommonLocalize.buttonCopy(), LocalizeValue.empty(), PlatformIconGroup.actionsCopy());
            }

            @Override
            @RequiredUIAccess
            public void actionPerformed(AnActionEvent e) {
                myTable.stopEditing();
                for (Row row : List.copyOf(myTable.getSelectedItems())) {
                    addRow(new Row(row.myEnabled, row.myPattern));
                }
            }

            @Override
            public void update(AnActionEvent e) {
                e.getPresentation().setEnabled(myEnabled && myHasSelection);
            }
        }
    }
}
