// Copyright 2000-2021 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
/*
 * Copyright 2013-2026 consulo.io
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
package com.jetbrains.python.impl.refactoring.introduce.field;

import com.jetbrains.python.impl.refactoring.introduce.IntroduceHandler;
import consulo.language.editor.refactoring.introduce.inplace.KeyboardComboSwitcher;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.ComboBox;
import consulo.ui.Component;
import consulo.ui.Label;
import consulo.ui.Space;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.layout.DockLayout;
import consulo.ui.layout.LayoutStyle;

import java.util.EnumSet;

/**
 * @author yole
 */
public class PyIntroduceFieldPanel {
    private final DockLayout myRootPanel;
    private final ComboBox<IntroduceHandler.InitPlace> myInitializerPlaceCombo;

    @RequiredUIAccess
    public PyIntroduceFieldPanel(Project project, EnumSet<IntroduceHandler.InitPlace> initPlaces) {
        ComboBox.Builder<IntroduceHandler.InitPlace> placesBuilder = ComboBox.<IntroduceHandler.InitPlace>builder()
            .add(IntroduceHandler.InitPlace.SAME_METHOD, LocalizeValue.localizeTODO("current method"))
            .add(IntroduceHandler.InitPlace.CONSTRUCTOR, LocalizeValue.localizeTODO("constructor"));
        if (initPlaces.contains(IntroduceHandler.InitPlace.SET_UP)) {
            placesBuilder.add(IntroduceHandler.InitPlace.SET_UP, PyLocalize.refactoringIntroduceFieldSetupMethod());
        }
        myInitializerPlaceCombo = placesBuilder.build();
        myInitializerPlaceCombo.setValue(IntroduceHandler.InitPlace.SAME_METHOD, false);

        Label label = Label.create(PyLocalize.formIntroduceFieldInitializeIn());
        label.setTarget(myInitializerPlaceCombo);

        myRootPanel = DockLayout.create();
        myRootPanel.addStyle(LayoutStyle.TRANSPARENT_BACKGROUND);
        myRootPanel.left(label);
        myRootPanel.center(myInitializerPlaceCombo);
        myRootPanel.paddingBuilder().leftSet(Space.MEDIUM).rightSet(Space.LARGE).apply();

        KeyboardComboSwitcher.setupActions(myInitializerPlaceCombo, project);
    }

    public Component getRootPanel() {
        return myRootPanel;
    }

    public IntroduceHandler.InitPlace getInitPlace() {
        IntroduceHandler.InitPlace initPlace = myInitializerPlaceCombo.getValue();
        return initPlace != null ? initPlace : IntroduceHandler.InitPlace.SAME_METHOD;
    }
}
