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
package com.jetbrains.python.formatter;

import com.jetbrains.python.PythonFileType;
import com.jetbrains.python.PythonLanguage;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.codeStyle.WrapType;
import consulo.language.codeStyle.property.CodeStyleDescription;
import consulo.language.codeStyle.property.CodeStylePage;
import consulo.language.codeStyle.property.LanguageCodeStyleProvider;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.codeStyle.property.StandardCodeStylePages;
import consulo.language.codeStyle.property.StandardIndents;
import consulo.localize.LocalizeValue;
import consulo.python.psi.localize.PyCodeStyleLocalize;

/**
 * @author VISTALL
 * @since 2026-12-28
 */
@ExtensionImpl
public class PyCodeStyleProvider implements LanguageCodeStyleProvider {
    @Override
    public Language getLanguage() {
        return PythonLanguage.INSTANCE;
    }

    @Override
    public void describe(CodeStyleDescription description) {
        description.group(PyCodeStyle.GROUP);
        description.defaults()
            .set(StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS_IN_CALLS, true)
            // the formatter asks these two for many spacings, so a bigger default has side effects
            .set(StandardCodeStyle.KEEP_BLANK_LINES_IN_DECLARATIONS, 1)
            .set(StandardCodeStyle.KEEP_BLANK_LINES_IN_CODE, 1)
            .set(StandardCodeStyle.METHOD_PARAMETERS_WRAP, WrapType.NORMAL)
            .set(StandardCodeStyle.CALL_PARAMETERS_WRAP, WrapType.NORMAL);

        description.indents(StandardIndents.SMART);
        description.page(StandardCodeStylePages.INDENTS).sample(PyCodeStyleLocalize.codestyleIndents(), PythonFileType.INSTANCE);

        describeSpaces(description);
        describeBlankLines(description);
        describeWrapping(description);
        describeImports(description);
        describeOther(description);
    }

    private static void describeSpaces(CodeStyleDescription description) {
        CodeStylePage page = description.page(StandardCodeStylePages.SPACES)
            .sample(PyCodeStyleLocalize.codestyleSpaces(), PythonFileType.INSTANCE)
            .add(
                StandardCodeStyle.SPACE_BEFORE_METHOD_PARENTHESES,
                StandardCodeStyle.SPACE_BEFORE_METHOD_CALL_PARENTHESES,
                PyCodeStyle.SPACE_BEFORE_LBRACKET,
                StandardCodeStyle.SPACE_AROUND_ASSIGNMENT_OPERATORS,
                StandardCodeStyle.SPACE_AROUND_EQUALITY_OPERATORS,
                StandardCodeStyle.SPACE_AROUND_RELATIONAL_OPERATORS,
                StandardCodeStyle.SPACE_AROUND_BITWISE_OPERATORS,
                StandardCodeStyle.SPACE_AROUND_ADDITIVE_OPERATORS
            );
        // Python has one more of them
        page.section(StandardCodeStyle.SPACE_AROUND_MULTIPLICATIVE_OPERATORS.getSection())
            .add(
                StandardCodeStyle.SPACE_AROUND_MULTIPLICATIVE_OPERATORS,
                PyCodeStyleLocalize.optionSpaceAroundMultiplicativeOperators()
            );
        page.add(
            StandardCodeStyle.SPACE_AROUND_SHIFT_OPERATORS,
            PyCodeStyle.SPACE_AROUND_POWER_OPERATOR,
            PyCodeStyle.SPACE_AROUND_EQ_IN_NAMED_PARAMETER,
            PyCodeStyle.SPACE_AROUND_EQ_IN_KEYWORD_ARGUMENT,
            StandardCodeStyle.SPACE_WITHIN_BRACKETS,
            PyCodeStyle.SPACE_WITHIN_BRACES,
            StandardCodeStyle.SPACE_WITHIN_METHOD_PARENTHESES,
            StandardCodeStyle.SPACE_WITHIN_EMPTY_METHOD_PARENTHESES,
            StandardCodeStyle.SPACE_WITHIN_METHOD_CALL_PARENTHESES,
            StandardCodeStyle.SPACE_WITHIN_EMPTY_METHOD_CALL_PARENTHESES,
            StandardCodeStyle.SPACE_BEFORE_COMMA,
            StandardCodeStyle.SPACE_AFTER_COMMA,
            StandardCodeStyle.SPACE_BEFORE_SEMICOLON,
            PyCodeStyle.SPACE_BEFORE_PY_COLON,
            PyCodeStyle.SPACE_AFTER_PY_COLON,
            PyCodeStyle.SPACE_BEFORE_BACKSLASH,
            PyCodeStyle.SPACE_BEFORE_NUMBER_SIGN,
            PyCodeStyle.SPACE_AFTER_NUMBER_SIGN
        );
    }

    private static void describeBlankLines(CodeStyleDescription description) {
        CodeStylePage page = description.page(StandardCodeStylePages.BLANK_LINES)
            .sample(PyCodeStyleLocalize.codestyleBlanklines(), PythonFileType.INSTANCE);
        page.section(StandardCodeStyle.KEEP_BLANK_LINES_IN_CODE.getSection())
            .add(StandardCodeStyle.KEEP_BLANK_LINES_IN_DECLARATIONS, PyCodeStyleLocalize.optionKeepBlankLinesInDeclarations())
            .add(StandardCodeStyle.KEEP_BLANK_LINES_IN_CODE, PyCodeStyleLocalize.optionKeepBlankLinesInCode());
        page.section(StandardCodeStyle.BLANK_LINES_AROUND_CLASS.getSection())
            .add(StandardCodeStyle.BLANK_LINES_AFTER_IMPORTS, PyCodeStyleLocalize.optionBlankLinesAfterImports())
            .add(PyCodeStyle.BLANK_LINES_AFTER_LOCAL_IMPORTS)
            .add(PyCodeStyle.BLANK_LINES_AROUND_TOP_LEVEL_CLASSES_FUNCTIONS)
            .add(StandardCodeStyle.BLANK_LINES_AROUND_CLASS, PyCodeStyleLocalize.optionBlankLinesAroundClass())
            .add(StandardCodeStyle.BLANK_LINES_AROUND_METHOD, PyCodeStyleLocalize.optionBlankLinesAroundMethod())
            .add(PyCodeStyle.BLANK_LINES_BEFORE_FIRST_METHOD);
    }

    private static void describeWrapping(CodeStyleDescription description) {
        CodeStylePage page = description.page(StandardCodeStylePages.WRAPPING)
            .sample(PyCodeStyleLocalize.codestyleWrapping(), PythonFileType.INSTANCE)
            .sampleRightMargin(30)
            .add(
                StandardCodeStyle.RIGHT_MARGIN,
                StandardCodeStyle.VISUAL_GUIDES,
                StandardCodeStyle.WRAP_ON_TYPING,
                StandardCodeStyle.WRAP_LONG_LINES,
                PyCodeStyle.HANG_CLOSING_BRACKETS,
                StandardCodeStyle.KEEP_LINE_BREAKS
            );

        LocalizeValue arguments = PyCodeStyleLocalize.sectionFunctionCallArguments();
        page.section(arguments)
            .add(StandardCodeStyle.CALL_PARAMETERS_WRAP, arguments)
            .add(StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS_IN_CALLS)
            .add(StandardCodeStyle.CALL_PARAMETERS_LPAREN_ON_NEXT_LINE)
            .add(StandardCodeStyle.CALL_PARAMETERS_RPAREN_ON_NEXT_LINE)
            .add(PyCodeStyle.USE_TRAILING_COMMA_IN_ARGUMENTS_LIST)
            .add(PyCodeStyle.USE_CONTINUATION_INDENT_FOR_ARGUMENTS);

        LocalizeValue parameters = PyCodeStyleLocalize.sectionFunctionDeclarationParameters();
        page.section(parameters)
            .add(StandardCodeStyle.METHOD_PARAMETERS_WRAP, parameters)
            .add(StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS)
            .add(StandardCodeStyle.METHOD_PARAMETERS_LPAREN_ON_NEXT_LINE)
            .add(StandardCodeStyle.METHOD_PARAMETERS_RPAREN_ON_NEXT_LINE)
            .add(PyCodeStyle.USE_TRAILING_COMMA_IN_PARAMETER_LIST)
            .add(PyCodeStyle.USE_CONTINUATION_INDENT_FOR_PARAMETERS);

        page.add(
            PyCodeStyle.ALIGN_COLLECTIONS_AND_COMPREHENSIONS,
            PyCodeStyle.USE_TRAILING_COMMA_IN_COLLECTIONS,
            PyCodeStyle.USE_CONTINUATION_INDENT_FOR_COLLECTION_AND_COMPREHENSIONS,
            PyCodeStyle.NEW_LINE_AFTER_COLON,
            PyCodeStyle.NEW_LINE_AFTER_COLON_MULTI_CLAUSE,
            PyCodeStyle.FROM_IMPORT_WRAPPING,
            PyCodeStyle.ALIGN_MULTILINE_IMPORTS,
            PyCodeStyle.FROM_IMPORT_NEW_LINE_AFTER_LEFT_PARENTHESIS,
            PyCodeStyle.FROM_IMPORT_NEW_LINE_BEFORE_RIGHT_PARENTHESIS,
            PyCodeStyle.FROM_IMPORT_PARENTHESES_FORCE_IF_MULTILINE,
            PyCodeStyle.FROM_IMPORT_TRAILING_COMMA_IF_MULTILINE,
            PyCodeStyle.LIST_WRAPPING,
            PyCodeStyle.LIST_NEW_LINE_AFTER_LEFT_BRACKET,
            PyCodeStyle.LIST_NEW_LINE_BEFORE_RIGHT_BRACKET,
            PyCodeStyle.SET_WRAPPING,
            PyCodeStyle.SET_NEW_LINE_AFTER_LEFT_BRACE,
            PyCodeStyle.SET_NEW_LINE_BEFORE_RIGHT_BRACE,
            PyCodeStyle.TUPLE_WRAPPING,
            PyCodeStyle.TUPLE_NEW_LINE_AFTER_LEFT_PARENTHESIS,
            PyCodeStyle.TUPLE_NEW_LINE_BEFORE_RIGHT_PARENTHESIS,
            PyCodeStyle.DICT_WRAPPING,
            PyCodeStyle.DICT_NEW_LINE_AFTER_LEFT_BRACE,
            PyCodeStyle.DICT_NEW_LINE_BEFORE_RIGHT_BRACE,
            PyCodeStyle.ALIGN_CONSECUTIVE_ASSIGNMENTS
        );
    }

    private static void describeImports(CodeStyleDescription description) {
        CodeStylePage page = description.page(PyCodeStyle.IMPORTS);
        page.section(LocalizeValue.empty())
            .add(PyCodeStyle.OPTIMIZE_IMPORTS_SORT_IMPORTS)
            .child(PyCodeStyle.OPTIMIZE_IMPORTS_SORT_NAMES_IN_FROM_IMPORTS)
            .child(PyCodeStyle.OPTIMIZE_IMPORTS_SORT_BY_TYPE_FIRST)
            .child(PyCodeStyle.OPTIMIZE_IMPORTS_CASE_INSENSITIVE_ORDER);
        page.add(
            PyCodeStyle.OPTIMIZE_IMPORTS_JOIN_FROM_IMPORTS_WITH_SAME_SOURCE,
            PyCodeStyle.OPTIMIZE_IMPORTS_ALWAYS_SPLIT_FROM_IMPORTS
        );
    }

    private static void describeOther(CodeStyleDescription description) {
        description.page(PyCodeStyle.OTHER)
            .sample(PyCodeStyleLocalize.codestyleOther(), PythonFileType.INSTANCE)
            .sampleRightMargin(80)
            .add(
                PyCodeStyle.DICT_ALIGNMENT,
                PyCodeStyle.BLANK_LINE_AT_FILE_END,
                PyCodeStyle.FORMAT_INJECTED_FRAGMENTS,
                PyCodeStyle.ADD_INDENT_INSIDE_INJECTIONS
            );
    }
}
