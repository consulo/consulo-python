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
package com.jetbrains.python.impl.refactoring.classes.membersManager.vp;

import java.util.ArrayList;
import java.util.Collection;


import consulo.language.editor.refactoring.RefactoringBundle;
import consulo.language.editor.refactoring.classMember.MemberInfoModel;
import consulo.util.collection.MultiMap;
import com.jetbrains.python.psi.PyClass;
import com.jetbrains.python.psi.PyElement;
import com.jetbrains.python.impl.refactoring.classes.PyMemberInfoStorage;
import com.jetbrains.python.impl.refactoring.classes.membersManager.PyMemberInfo;

/**
 * All presenters that use members inherits this class.
 * <strong>Warning</strong>: Do not inherit it directly.
 * Check {@link MembersBasedPresenterNoPreviewImpl}
 * or {@link MembersBasedPresenterWithPreviewImpl} instead
 *
 * @param <T> view for that presenter
 * @param <M> Type of model {@link #myModel}
 * @author Ilya.Kazakevich
 */
public abstract class MembersBasedPresenterImpl<T extends MembersBasedView<?>, M extends MemberInfoModel<PyElement, PyMemberInfo<PyElement>>> implements MembersBasedPresenter
{
	protected final T myView;
	protected final PyClass myClassUnderRefactoring;
	protected final PyMemberInfoStorage myStorage;
	/**
	 * Member model
	 */
	protected final M myModel;

	/**
	 * @param view                  View for presenter
	 * @param classUnderRefactoring class to be refactored
	 * @param infoStorage           info storage
	 * @param model                 Member model (to be used for dependencies checking)
	 */
	MembersBasedPresenterImpl(T view, PyClass classUnderRefactoring, PyMemberInfoStorage infoStorage, M model)
	{
		myView = view;
		myClassUnderRefactoring = classUnderRefactoring;
		myStorage = infoStorage;
		myModel = model;
	}

	//TODO: Mark Async ?
	@Override
	public void okClicked()
	{
		MultiMap<PyClass, PyMemberInfo<?>> conflicts = getConflicts();
		Collection<PyMemberInfo<?>> dependencyConflicts = new ArrayList<>();
		for(PyMemberInfo<PyElement> memberInfo : myStorage.getClassMemberInfos(myClassUnderRefactoring))
		{
			if(myModel.checkForProblems(memberInfo) != MemberInfoModel.OK)
			{
				dependencyConflicts.add(memberInfo);
			}
		}

		if(conflicts.isEmpty() && dependencyConflicts.isEmpty())
		{
			validateAndRefactor();
			return;
		}
		myView.showConflictsDialog(conflicts, dependencyConflicts).whenComplete((ok, error) -> {
			if(Boolean.TRUE.equals(ok))
			{
				validateAndRefactor();
			}
		});
	}

	private void validateAndRefactor()
	{
		try
		{
			validateView();
			doRefactor();
		}
		catch(BadDataException e)
		{
			myView.showError(e.getMessage()); //Show error message if presenter says view in invalid
		}
	}

	/**
	 * Validates view (used by presenter to check if view is valid).
	 * When overwrite, <strong>always</strong> call "super" <strong>first</strong>!
	 * Throw {@link BadDataException} in case of error.
	 * Do nothing, otherwise.
	 * Method is designed to be overwritten and exception is used to simplify this process: children do not need parent's result.
	 * They just call super.
	 *
	 * @throws BadDataException
	 */
	protected void validateView() throws BadDataException
	{
		if(myView.getSelectedMemberInfos().isEmpty())
		{
			throw new BadDataException(RefactoringBundle.message("no.members.selected"));
		}
	}

	/**
	 * Does refactoring itself
	 */
	abstract void doRefactor();

	/**
	 * Checks if one of destination classes already has members that should be moved, so conflict would take place.
	 *
	 * @return map of conflicts (if any)
	 * @see #getDestClassesToCheckConflicts()
	 */
	protected final MultiMap<PyClass, PyMemberInfo<?>> getConflicts()
	{
		MultiMap<PyClass, PyMemberInfo<?>> result = new MultiMap<>();
		Collection<PyMemberInfo<PyElement>> memberInfos = myView.getSelectedMemberInfos();
		for(PyClass destinationClass : getDestClassesToCheckConflicts())
		{
			for(PyMemberInfo<PyElement> pyMemberInfo : memberInfos)
			{
				if(pyMemberInfo.hasConflict(destinationClass))
				{
					result.putValue(destinationClass, pyMemberInfo);
				}
			}
		}
		return result;
	}

	/**
	 * @return classes where this refactoring will move members. To be used to check for conflicts (if one of target classes already has members)
	 * @see #getConflicts()
	 */
	protected abstract Iterable<? extends PyClass> getDestClassesToCheckConflicts();
}
