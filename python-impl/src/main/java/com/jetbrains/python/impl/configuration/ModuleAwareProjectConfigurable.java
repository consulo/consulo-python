/*
 * Copyright 2000-2014 JetBrains s.r.o.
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
package com.jetbrains.python.impl.configuration;

import consulo.configurable.Configurable;
import consulo.configurable.ConfigurationException;
import consulo.configurable.SearchableConfigurable;
import consulo.configurable.UnnamedConfigurable;
import consulo.disposer.Disposable;
import consulo.localize.LocalizeValue;
import consulo.module.Module;
import consulo.module.ModuleManager;
import consulo.module.ui.awt.ModuleListCellRenderer;
import consulo.project.Project;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.ex.awt.CollectionListModel;
import consulo.ui.ex.awt.JBList;
import consulo.ui.ex.awt.JBScrollPane;
import consulo.ui.ex.awt.Splitter;
import consulo.ui.ex.awt.speedSearch.ListSpeedSearch;
import consulo.ui.ex.awtUnsafe.TargetAWT;
import consulo.util.collection.ContainerUtil;
import org.jspecify.annotations.Nullable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author yole
 */
@Deprecated
public abstract class ModuleAwareProjectConfigurable<T extends UnnamedConfigurable> implements SearchableConfigurable, Configurable.NoScroll {
  private final Project myProject;
  private final LocalizeValue myDisplayName;
  private final String myHelpTopic;
  private final Map<Module, T> myModuleConfigurables = new HashMap<>();

  public ModuleAwareProjectConfigurable(Project project, LocalizeValue displayName, String helpTopic) {
    myProject = project;
    myDisplayName = displayName;
    myHelpTopic = helpTopic;
  }

  @Override
  public LocalizeValue getDisplayName() {
    return myDisplayName;
  }

  @Override
  public String getHelpTopic() {
    return myHelpTopic;
  }

  protected boolean isSuitableForModule(Module module) {
    return true;
  }

  @RequiredUIAccess
  @Override
  public consulo.ui.@Nullable Component createUIComponent(Disposable parentDisposable) {
    if (myProject.isDefault()) {
      T configurable = createDefaultProjectConfigurable();
      if (configurable != null) {
        myModuleConfigurables.put(null, configurable);
        return configurable.createUIComponent(parentDisposable);
      }
    }
    List<Module> modules = ContainerUtil.filter(ModuleManager.getInstance(myProject).getSortedModules(), this::isSuitableForModule);
    if (modules.size() == 1) {
      Module module = modules.get(0);
      T configurable = createModuleConfigurable(module);
      myModuleConfigurables.put(module, configurable);
      return configurable.createUIComponent(parentDisposable);
    }
    Splitter splitter = new Splitter(false, 0.25f);
    JBList<Module> moduleList = new JBList<>(new CollectionListModel<>(modules));
    new ListSpeedSearch<>(moduleList, Module::getName);
    moduleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    moduleList.setCellRenderer(new ModuleListCellRenderer());
    splitter.setFirstComponent(new JBScrollPane(moduleList));
    CardLayout layout = new CardLayout();
    JPanel cardPanel = new JPanel(layout);
    splitter.setSecondComponent(cardPanel);
    for (Module module : modules) {
      T configurable = createModuleConfigurable(module);
      myModuleConfigurables.put(module, configurable);
      JComponent component = new JBScrollPane(TargetAWT.to(configurable.createUIComponent(parentDisposable)));
      component.setBorder(new EmptyBorder(0, 0, 0, 0));
      cardPanel.add(component, module.getName());
    }
    moduleList.addListSelectionListener(e -> {
      Module value = moduleList.getSelectedValue();
      layout.show(cardPanel, value.getName());
    });
    if (modules.size() > 0) {
      moduleList.setSelectedIndex(0);
      layout.show(cardPanel, modules.get(0).getName());
    }
    return TargetAWT.wrap(splitter);
  }

  @Nullable
  protected T createDefaultProjectConfigurable() {
    return null;
  }

  protected abstract T createModuleConfigurable(Module module);

  @Override
  @RequiredUIAccess
  public boolean isModified() {
    for (T configurable : myModuleConfigurables.values()) {
      if (configurable.isModified()) {
        return true;
      }
    }
    return false;
  }

  @Override
  @RequiredUIAccess
  public void apply() throws ConfigurationException {
    for (T configurable : myModuleConfigurables.values()) {
      configurable.apply();
    }
  }

  @Override
  @RequiredUIAccess
  public void reset() {
    for (T configurable : myModuleConfigurables.values()) {
      configurable.reset();
    }
  }

  @Override
  @RequiredUIAccess
  public void disposeUIResources() {
    for (T configurable : myModuleConfigurables.values()) {
      configurable.disposeUIResources();
    }
    myModuleConfigurables.clear();
  }

  @Override
  public String getId() {
    return getClass().getName();
  }

  @Override
  public Runnable enableSearch(String option) {
    return null;
  }

  protected final Project getProject() {
    return myProject;
  }
}
