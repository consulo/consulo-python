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
package com.jetbrains.python.impl.refactoring.classes.membersManager;

import com.jetbrains.python.psi.PyClass;
import consulo.language.editor.refactoring.localize.RefactoringLocalize;
import consulo.language.editor.refactoring.ui.ConflictsDialogDescriptor;
import consulo.language.editor.refactoring.ui.RefactoringUIUtil;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.python.impl.localize.PyLocalize;
import consulo.util.collection.MultiMap;

import java.util.Collection;

/**
 * Displays error messages about fact that destination class already contains some member infos
 * or members under refactoring would not be available at the new place.
 *
 * @author Ilya.Kazakevich
 */
public class MembersConflictDialog extends ConflictsDialogDescriptor {
    /**
     * @param project               project under refactoring
     * @param duplicatesConflict    duplicates conflicts : that means destination class has the same member.
     *                              If member "foo" already exists in class "bar": pass [bar] -] [foo].
     * @param dependenciesConflicts dependency conflict: list of elements used by member under refactoring and would not be available
     *                              at new destination. If user wants to move method, that uses field "bar" which would not be available at new class,
     *                              pass [bar] field
     */
    public MembersConflictDialog(
        Project project,
        MultiMap<PyClass, PyMemberInfo<?>> duplicatesConflict,
        Collection<PyMemberInfo<?>> dependenciesConflicts
    ) {
        super(project, convertDescription(duplicatesConflict, dependenciesConflicts), null, true, false);
    }

    private static MultiMap<PsiElement, LocalizeValue> convertDescription(
        MultiMap<PyClass, PyMemberInfo<?>> duplicateConflictDescriptions,
        Collection<PyMemberInfo<?>> dependenciesConflicts
    ) {
        MultiMap<PsiElement, LocalizeValue> result = new MultiMap<>();
        for (PyClass aClass : duplicateConflictDescriptions.keySet()) {
            for (PyMemberInfo<?> pyMemberInfo : duplicateConflictDescriptions.get(aClass)) {
                LocalizeValue message = RefactoringLocalize.zeroAlreadyContainsA1(
                    RefactoringUIUtil.getDescription(aClass, false),
                    RefactoringUIUtil.getDescription(
                        pyMemberInfo.getMember(),
                        false
                    )
                );
                result.putValue(aClass, message);
            }
        }

        for (PyMemberInfo<?> memberUnderConflict : dependenciesConflicts) {
            result.putValue(
                memberUnderConflict.getMember(),
                PyLocalize.refactoringWillNotBeAccessible(RefactoringUIUtil.getDescription(memberUnderConflict.getMember(), false))
            );
        }

        return result;
    }
}
