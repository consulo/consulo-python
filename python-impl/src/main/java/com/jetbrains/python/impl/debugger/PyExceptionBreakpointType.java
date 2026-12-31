// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.jetbrains.python.impl.debugger;

import com.google.common.collect.Maps;
import com.jetbrains.python.impl.PyClassTreeChooserDialog;
import com.jetbrains.python.impl.psi.PyUtil;
import com.jetbrains.python.psi.PyClass;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.ReadAction;
import consulo.execution.debug.XDebuggerManager;
import consulo.execution.debug.breakpoint.XBreakpoint;
import consulo.execution.debug.breakpoint.XBreakpointType;
import consulo.execution.debug.breakpoint.ui.XBreakpointCustomPropertiesPanel;
import consulo.execution.debug.evaluation.XDebuggerEditorsProvider;
import consulo.execution.debug.icon.ExecutionDebugIconGroup;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.platform.base.icon.PlatformIconGroup;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.ui.CheckBox;
import consulo.ui.Component;
import consulo.ui.ImageBox;
import consulo.ui.Space;
import consulo.ui.annotation.RequiredUIAccess;
import consulo.ui.image.Image;
import consulo.ui.layout.HorizontalLayout;
import consulo.ui.layout.LabeledLayout;
import consulo.ui.layout.VerticalLayout;
import consulo.util.lang.Pair;
import consulo.virtualFileSystem.VirtualFile;
import org.jspecify.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.function.Predicate;
import javax.swing.JComponent;


@ExtensionImpl
public final class PyExceptionBreakpointType
  extends XBreakpointType<XBreakpoint<PyExceptionBreakpointProperties>, PyExceptionBreakpointProperties> {

    private static final String BASE_EXCEPTION = "BaseException";

    public PyExceptionBreakpointType() {
        super("python-exception", PyLocalize.debuggerExceptionBreakpointType().get());
    }

    @Override
    public Image getEnabledIcon() {
        return ExecutionDebugIconGroup.breakpointBreakpointexception();
    }

    @Override
    public Image getDisabledIcon() {
        return ExecutionDebugIconGroup.breakpointBreakpointexceptiondisabled();
    }

    @Override
    public PyExceptionBreakpointProperties createProperties() {
        return new PyExceptionBreakpointProperties(BASE_EXCEPTION);
    }

    @Override
    public boolean isAddBreakpointButtonVisible() {
        return true;
    }

    @Override
    public XBreakpoint<PyExceptionBreakpointProperties> addBreakpoint(Project project, JComponent parentComponent) {
        PyClassTreeChooserDialog dialog = new PyClassTreeChooserDialog(PyLocalize.debuggerExceptionBreakpointSelectExceptionClass().get(),
                                                                             project,
                                                                             GlobalSearchScope.allScope(project),
                                                                             new PyExceptionCachingFilter(), null);

        dialog.showDialog();

        // on ok
        PyClass pyClass = dialog.getSelected();
        if (pyClass != null) {
            String qualifiedName = pyClass.getQualifiedName();
            assert qualifiedName != null : "Qualified name of the class shouldn't be null";
            return XDebuggerManager.getInstance(project).getBreakpointManager()
              .addBreakpoint(this, new PyExceptionBreakpointProperties(qualifiedName));
        }
        return null;
    }

    private static class PyExceptionCachingFilter implements Predicate<PyClass> {
        private final HashMap<Integer, Pair<WeakReference<PyClass>, Boolean>> processedElements = Maps.newHashMap();

        @Override
        public boolean test(PyClass pyClass) {
            VirtualFile virtualFile = pyClass.getContainingFile().getVirtualFile();
            if (virtualFile == null) {
                return false;
            }

            int key = pyClass.hashCode();
            Pair<WeakReference<PyClass>, Boolean> pair = processedElements.get(key);
            boolean isException;
            if (pair == null || pair.first.get() != pyClass) {
                isException = ReadAction.compute(() -> PyUtil.isExceptionClass(pyClass));
                processedElements.put(key, Pair.create(new WeakReference<>(pyClass), isException));
            }
            else {
                isException = pair.second;
            }
            return isException;
        }
    }

    @Override
    public String getBreakpointsDialogHelpTopic() {
        return "reference.dialogs.breakpoints";
    }

    @Override
    public String getDisplayText(XBreakpoint<PyExceptionBreakpointProperties> breakpoint) {
        PyExceptionBreakpointProperties properties = breakpoint.getProperties();
        if (properties != null) {
            String exception = properties.getException();
            if (BASE_EXCEPTION.equals(exception)) {
                return PyLocalize.debuggerExceptionBreakpointAnyException().get();
            }
            return exception;
        }
        return "";
    }

    @Override
    public @Nullable XDebuggerEditorsProvider getEditorsProvider(XBreakpoint<PyExceptionBreakpointProperties> breakpoint,
                                                                 Project project) {
        return new PyDebuggerEditorsProvider();
    }

    @Override
    public XBreakpoint<PyExceptionBreakpointProperties> createDefaultBreakpoint(XBreakpointCreator<PyExceptionBreakpointProperties> creator) {
        XBreakpoint<PyExceptionBreakpointProperties> breakpoint = creator.createBreakpoint(createDefaultBreakpointProperties());
        breakpoint.setEnabled(true);
        return breakpoint;
    }

    private static PyExceptionBreakpointProperties createDefaultBreakpointProperties() {
        PyExceptionBreakpointProperties p = new PyExceptionBreakpointProperties(BASE_EXCEPTION);
        p.setNotifyOnTerminate(true);
        p.setNotifyOnlyOnFirst(false);
        return p;
    }

    @Override
    public XBreakpointCustomPropertiesPanel<XBreakpoint<PyExceptionBreakpointProperties>> createCustomPropertiesPanel(Project project) {
        return new PyExceptionBreakpointPropertiesPanel();
    }


    private static class PyExceptionBreakpointPropertiesPanel
      extends XBreakpointCustomPropertiesPanel<XBreakpoint<PyExceptionBreakpointProperties>> {
        private CheckBox myNotifyOnTerminateCheckBox;
        private CheckBox myNotifyOnRaiseCheckBox;
        private CheckBox myIgnoreLibrariesCheckBox;

        @Override
        @RequiredUIAccess
        public Component getUIComponent() {
            myNotifyOnTerminateCheckBox = CheckBox.create(PyLocalize.debuggerExceptionBreakpointOnTermination());
            myNotifyOnRaiseCheckBox = CheckBox.create(PyLocalize.debuggerExceptionBreakpointOnRaise());
            myIgnoreLibrariesCheckBox = CheckBox.create(PyLocalize.debuggerExceptionBreakpointIgnoreLibraryFiles());

            ImageBox warningIcon = ImageBox.create(PlatformIconGroup.generalBalloonwarning());
            warningIcon.setToolTipText(PyLocalize.debuggerWarningMessage());

            VerticalLayout layout = VerticalLayout.create();
            layout.add(myNotifyOnTerminateCheckBox);
            layout.add(HorizontalLayout.create(Space.SMALL).add(myNotifyOnRaiseCheckBox).add(warningIcon));
            layout.add(myIgnoreLibrariesCheckBox);
            return LabeledLayout.create(PyLocalize.debuggerExceptionBreakpointActivationPolicy(), layout);
        }

        @Override
        @RequiredUIAccess
        public void saveTo(XBreakpoint<PyExceptionBreakpointProperties> breakpoint) {
            breakpoint.getProperties().setNotifyOnTerminate(myNotifyOnTerminateCheckBox.getValueOrError());
            breakpoint.getProperties().setNotifyOnlyOnFirst(myNotifyOnRaiseCheckBox.getValueOrError());
            breakpoint.getProperties().setIgnoreLibraries(myIgnoreLibrariesCheckBox.getValueOrError());
        }

        @Override
        @RequiredUIAccess
        public void loadFrom(XBreakpoint<PyExceptionBreakpointProperties> breakpoint) {
            myIgnoreLibrariesCheckBox.setValue(breakpoint.getProperties().isIgnoreLibraries(), false);
            myNotifyOnTerminateCheckBox.setValue(breakpoint.getProperties().isNotifyOnTerminate(), false);
            myNotifyOnRaiseCheckBox.setValue(breakpoint.getProperties().isNotifyOnlyOnFirst(), false);
        }
    }
}


