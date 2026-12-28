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

import com.jetbrains.python.PythonLanguage;
import consulo.language.codeStyle.CodeStyle;
import consulo.language.codeStyle.CodeStyleSettings;
import consulo.language.codeStyle.WrapType;
import consulo.language.codeStyle.property.CodeStyleChoice;
import consulo.language.codeStyle.property.CodeStyleChoices;
import consulo.language.codeStyle.property.CodeStylePageType;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStylePropertyGroup;
import consulo.language.codeStyle.property.CodeStyleValues;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.psi.PsiFile;
import consulo.python.psi.localize.PyCodeStyleLocalize;

import java.util.List;

/**
 * The options of the code style only Python has.
 *
 * @author VISTALL
 * @since 2026-12-28
 */
public final class PyCodeStyle {
    private static final int MAX_BLANK_LINES = 10;

    private static final List<CodeStyleChoice<PyDictAlignment>> DICT_ALIGNMENTS = List.of(
        new CodeStyleChoice<>(PyDictAlignment.NONE, "none", PyCodeStyleLocalize.dictAlignmentNone(), List.of("0")),
        new CodeStyleChoice<>(PyDictAlignment.ON_VALUE, "on_value", PyCodeStyleLocalize.dictAlignmentOnValue(), List.of("1")),
        new CodeStyleChoice<>(PyDictAlignment.ON_COLON, "on_colon", PyCodeStyleLocalize.dictAlignmentOnColon(), List.of("2"))
    );

    public static final CodeStylePropertyGroup GROUP = CodeStylePropertyGroup.create("Python");

    public static final CodeStylePageType IMPORTS = new CodeStylePageType("python.imports", PyCodeStyleLocalize.pageImports());

    public static final CodeStylePageType OTHER = new CodeStylePageType("python.other", PyCodeStyleLocalize.pageOther());

    // spaces

    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_LBRACKET = GROUP.bool("SPACE_BEFORE_LBRACKET")
        .title(PyCodeStyleLocalize.optionSpaceBeforeLeftBracket())
        .section(StandardCodeStyle.SPACE_BEFORE_METHOD_PARENTHESES.getSection())
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AROUND_POWER_OPERATOR = GROUP.bool("SPACE_AROUND_POWER_OPERATOR")
        .title(PyCodeStyleLocalize.optionSpaceAroundPowerOperator())
        .section(StandardCodeStyle.SPACE_AROUND_ASSIGNMENT_OPERATORS.getSection())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AROUND_EQ_IN_NAMED_PARAMETER =
        GROUP.bool("SPACE_AROUND_EQ_IN_NAMED_PARAMETER")
            .title(PyCodeStyleLocalize.optionSpaceAroundEqInNamedParameter())
            .section(StandardCodeStyle.SPACE_AROUND_ASSIGNMENT_OPERATORS.getSection())
            .build();

    public static final CodeStyleProperty<Boolean> SPACE_AROUND_EQ_IN_KEYWORD_ARGUMENT =
        GROUP.bool("SPACE_AROUND_EQ_IN_KEYWORD_ARGUMENT")
            .title(PyCodeStyleLocalize.optionSpaceAroundEqInKeywordArgument())
            .section(StandardCodeStyle.SPACE_AROUND_ASSIGNMENT_OPERATORS.getSection())
            .build();

    public static final CodeStyleProperty<Boolean> SPACE_WITHIN_BRACES = GROUP.bool("SPACE_WITHIN_BRACES")
        .title(PyCodeStyleLocalize.optionSpaceWithinBraces())
        .section(StandardCodeStyle.SPACE_WITHIN_BRACKETS.getSection())
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_PY_COLON = GROUP.bool("SPACE_BEFORE_PY_COLON")
        .title(StandardCodeStyle.SPACE_BEFORE_COLON.getTitle())
        .section(StandardCodeStyle.SPACE_BEFORE_COMMA.getSection())
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AFTER_PY_COLON = GROUP.bool("SPACE_AFTER_PY_COLON")
        .title(StandardCodeStyle.SPACE_AFTER_COLON.getTitle())
        .section(StandardCodeStyle.SPACE_BEFORE_COMMA.getSection())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_BACKSLASH = GROUP.bool("SPACE_BEFORE_BACKSLASH")
        .title(PyCodeStyleLocalize.optionSpaceBeforeBackslash())
        .section(StandardCodeStyle.SPACE_BEFORE_COMMA.getSection())
        .defaultValue(true)
        .build();

    /**
     * Only the checks of pycodestyle ask it, the formatter always puts two spaces before a comment.
     */
    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_NUMBER_SIGN = GROUP.bool("SPACE_BEFORE_NUMBER_SIGN")
        .title(PyCodeStyleLocalize.optionSpaceBeforeNumberSign())
        .section(StandardCodeStyle.SPACE_BEFORE_COMMA.getSection())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AFTER_NUMBER_SIGN = GROUP.bool("SPACE_AFTER_NUMBER_SIGN")
        .title(PyCodeStyleLocalize.optionSpaceAfterNumberSign())
        .section(StandardCodeStyle.SPACE_BEFORE_COMMA.getSection())
        .defaultValue(true)
        .build();

    // blank lines

    public static final CodeStyleProperty<Integer> BLANK_LINES_AFTER_LOCAL_IMPORTS =
        GROUP.integer("BLANK_LINES_AFTER_LOCAL_IMPORTS", 0, MAX_BLANK_LINES)
            .title(PyCodeStyleLocalize.optionBlankLinesAfterLocalImports())
            .section(StandardCodeStyle.BLANK_LINES_AROUND_CLASS.getSection())
            .build();

    public static final CodeStyleProperty<Integer> BLANK_LINES_AROUND_TOP_LEVEL_CLASSES_FUNCTIONS =
        GROUP.integer("BLANK_LINES_AROUND_TOP_LEVEL_CLASSES_FUNCTIONS", 0, MAX_BLANK_LINES)
            .title(PyCodeStyleLocalize.optionBlankLinesAroundTopLevelClassesFunctions())
            .section(StandardCodeStyle.BLANK_LINES_AROUND_CLASS.getSection())
            .defaultValue(2)
            .build();

    public static final CodeStyleProperty<Integer> BLANK_LINES_BEFORE_FIRST_METHOD =
        GROUP.integer("BLANK_LINES_BEFORE_FIRST_METHOD", 0, MAX_BLANK_LINES)
            .title(PyCodeStyleLocalize.optionBlankLinesBeforeFirstMethod())
            .section(StandardCodeStyle.BLANK_LINES_AROUND_CLASS.getSection())
            .build();

    // wrapping

    /**
     * The closing bracket has the same indent as the items above it, like {@code --hang-closing} of pycodestyle.
     * It is about brackets with nothing behind the opening one on its line.
     */
    public static final CodeStyleProperty<Boolean> HANG_CLOSING_BRACKETS = GROUP.bool("HANG_CLOSING_BRACKETS")
        .title(PyCodeStyleLocalize.optionHangClosingBrackets())
        .section(StandardCodeStyle.RIGHT_MARGIN.getSection())
        .build();

    public static final CodeStyleProperty<Boolean> USE_TRAILING_COMMA_IN_ARGUMENTS_LIST =
        GROUP.bool("USE_TRAILING_COMMA_IN_ARGUMENTS_LIST")
            .title(PyCodeStyleLocalize.optionForceTrailingCommaIfMultiline())
            .section(PyCodeStyleLocalize.sectionFunctionCallArguments())
            .build();

    public static final CodeStyleProperty<Boolean> USE_CONTINUATION_INDENT_FOR_ARGUMENTS =
        GROUP.bool("USE_CONTINUATION_INDENT_FOR_ARGUMENTS")
            .title(PyCodeStyleLocalize.optionUseContinuationIndent())
            .section(PyCodeStyleLocalize.sectionFunctionCallArguments())
            .build();

    public static final CodeStyleProperty<Boolean> USE_TRAILING_COMMA_IN_PARAMETER_LIST =
        GROUP.bool("USE_TRAILING_COMMA_IN_PARAMETER_LIST")
            .title(PyCodeStyleLocalize.optionForceTrailingCommaIfMultiline())
            .section(PyCodeStyleLocalize.sectionFunctionDeclarationParameters())
            .build();

    /**
     * PEP 8 wants it for the parameters, else they can't be told from the body of the function.
     */
    public static final CodeStyleProperty<Boolean> USE_CONTINUATION_INDENT_FOR_PARAMETERS =
        GROUP.bool("USE_CONTINUATION_INDENT_FOR_PARAMETERS")
            .title(PyCodeStyleLocalize.optionUseContinuationIndent())
            .section(PyCodeStyleLocalize.sectionFunctionDeclarationParameters())
            .defaultValue(true)
            .build();

    public static final CodeStyleProperty<Boolean> ALIGN_COLLECTIONS_AND_COMPREHENSIONS =
        GROUP.bool("ALIGN_COLLECTIONS_AND_COMPREHENSIONS")
            .title(StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS.getTitle())
            .section(PyCodeStyleLocalize.sectionCollectionsAndComprehensions())
            .defaultValue(true)
            .build();

    public static final CodeStyleProperty<Boolean> USE_TRAILING_COMMA_IN_COLLECTIONS =
        GROUP.bool("USE_TRAILING_COMMA_IN_COLLECTIONS")
            .title(PyCodeStyleLocalize.optionForceTrailingCommaIfMultiline())
            .section(PyCodeStyleLocalize.sectionCollectionsAndComprehensions())
            .build();

    public static final CodeStyleProperty<Boolean> USE_CONTINUATION_INDENT_FOR_COLLECTION_AND_COMPREHENSIONS =
        GROUP.bool("USE_CONTINUATION_INDENT_FOR_COLLECTION_AND_COMPREHENSIONS")
            .title(PyCodeStyleLocalize.optionUseContinuationIndent())
            .section(PyCodeStyleLocalize.sectionCollectionsAndComprehensions())
            .build();

    public static final CodeStyleProperty<Boolean> NEW_LINE_AFTER_COLON = GROUP.bool("NEW_LINE_AFTER_COLON")
        .title(PyCodeStyleLocalize.optionNewLineAfterColon())
        .section(PyCodeStyleLocalize.sectionForceNewLineAfterColon())
        .build();

    public static final CodeStyleProperty<Boolean> NEW_LINE_AFTER_COLON_MULTI_CLAUSE =
        GROUP.bool("NEW_LINE_AFTER_COLON_MULTI_CLAUSE")
            .title(PyCodeStyleLocalize.optionNewLineAfterColonMultiClause())
            .section(PyCodeStyleLocalize.sectionForceNewLineAfterColon())
            .defaultValue(true)
            .build();

    /**
     * The names of one "from" import.
     */
    public static final CodeStyleProperty<WrapType> FROM_IMPORT_WRAPPING =
        GROUP.choice("FROM_IMPORT_WRAPPING", CodeStyleChoices.WRAP)
            .title(PyCodeStyleLocalize.sectionFromImportStatements())
            .section(PyCodeStyleLocalize.sectionFromImportStatements())
            .defaultValue(WrapType.NORMAL)
            .build();

    public static final CodeStyleProperty<Boolean> ALIGN_MULTILINE_IMPORTS = GROUP.bool("ALIGN_MULTILINE_IMPORTS")
        .title(StandardCodeStyle.ALIGN_MULTILINE_PARAMETERS.getTitle())
        .section(PyCodeStyleLocalize.sectionFromImportStatements())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> FROM_IMPORT_NEW_LINE_AFTER_LEFT_PARENTHESIS =
        GROUP.bool("FROM_IMPORT_NEW_LINE_AFTER_LEFT_PARENTHESIS")
            .title(StandardCodeStyle.METHOD_PARAMETERS_LPAREN_ON_NEXT_LINE.getTitle())
            .section(PyCodeStyleLocalize.sectionFromImportStatements())
            .build();

    public static final CodeStyleProperty<Boolean> FROM_IMPORT_NEW_LINE_BEFORE_RIGHT_PARENTHESIS =
        GROUP.bool("FROM_IMPORT_NEW_LINE_BEFORE_RIGHT_PARENTHESIS")
            .title(StandardCodeStyle.METHOD_PARAMETERS_RPAREN_ON_NEXT_LINE.getTitle())
            .section(PyCodeStyleLocalize.sectionFromImportStatements())
            .build();

    public static final CodeStyleProperty<Boolean> FROM_IMPORT_PARENTHESES_FORCE_IF_MULTILINE =
        GROUP.bool("FROM_IMPORT_PARENTHESES_FORCE_IF_MULTILINE")
            .title(PyCodeStyleLocalize.optionForceParenthesesIfMultiline())
            .section(PyCodeStyleLocalize.sectionFromImportStatements())
            .build();

    public static final CodeStyleProperty<Boolean> FROM_IMPORT_TRAILING_COMMA_IF_MULTILINE =
        GROUP.bool("FROM_IMPORT_TRAILING_COMMA_IF_MULTILINE")
            .title(PyCodeStyleLocalize.optionForceTrailingCommaIfMultiline())
            .section(PyCodeStyleLocalize.sectionFromImportStatements())
            .build();

    public static final CodeStyleProperty<WrapType> LIST_WRAPPING = GROUP.choice("LIST_WRAPPING", CodeStyleChoices.WRAP)
        .title(PyCodeStyleLocalize.sectionListLiterals())
        .section(PyCodeStyleLocalize.sectionListLiterals())
        .defaultValue(WrapType.NORMAL)
        .build();

    public static final CodeStyleProperty<Boolean> LIST_NEW_LINE_AFTER_LEFT_BRACKET =
        GROUP.bool("LIST_NEW_LINE_AFTER_LEFT_BRACKET")
            .title(PyCodeStyleLocalize.optionNewLineAfterLeftBracket())
            .section(PyCodeStyleLocalize.sectionListLiterals())
            .build();

    public static final CodeStyleProperty<Boolean> LIST_NEW_LINE_BEFORE_RIGHT_BRACKET =
        GROUP.bool("LIST_NEW_LINE_BEFORE_RIGHT_BRACKET")
            .title(PyCodeStyleLocalize.optionRightBracketOnNewLine())
            .section(PyCodeStyleLocalize.sectionListLiterals())
            .build();

    public static final CodeStyleProperty<WrapType> SET_WRAPPING = GROUP.choice("SET_WRAPPING", CodeStyleChoices.WRAP)
        .title(PyCodeStyleLocalize.sectionSetLiterals())
        .section(PyCodeStyleLocalize.sectionSetLiterals())
        .defaultValue(WrapType.NORMAL)
        .build();

    public static final CodeStyleProperty<Boolean> SET_NEW_LINE_AFTER_LEFT_BRACE = GROUP.bool("SET_NEW_LINE_AFTER_LEFT_BRACE")
        .title(StandardCodeStyle.ARRAY_INITIALIZER_LBRACE_ON_NEXT_LINE.getTitle())
        .section(PyCodeStyleLocalize.sectionSetLiterals())
        .build();

    public static final CodeStyleProperty<Boolean> SET_NEW_LINE_BEFORE_RIGHT_BRACE = GROUP.bool("SET_NEW_LINE_BEFORE_RIGHT_BRACE")
        .title(StandardCodeStyle.ARRAY_INITIALIZER_RBRACE_ON_NEXT_LINE.getTitle())
        .section(PyCodeStyleLocalize.sectionSetLiterals())
        .build();

    public static final CodeStyleProperty<WrapType> TUPLE_WRAPPING = GROUP.choice("TUPLE_WRAPPING", CodeStyleChoices.WRAP)
        .title(PyCodeStyleLocalize.sectionParenthesizedTuples())
        .section(PyCodeStyleLocalize.sectionParenthesizedTuples())
        .defaultValue(WrapType.NORMAL)
        .build();

    public static final CodeStyleProperty<Boolean> TUPLE_NEW_LINE_AFTER_LEFT_PARENTHESIS =
        GROUP.bool("TUPLE_NEW_LINE_AFTER_LEFT_PARENTHESIS")
            .title(StandardCodeStyle.METHOD_PARAMETERS_LPAREN_ON_NEXT_LINE.getTitle())
            .section(PyCodeStyleLocalize.sectionParenthesizedTuples())
            .build();

    public static final CodeStyleProperty<Boolean> TUPLE_NEW_LINE_BEFORE_RIGHT_PARENTHESIS =
        GROUP.bool("TUPLE_NEW_LINE_BEFORE_RIGHT_PARENTHESIS")
            .title(StandardCodeStyle.METHOD_PARAMETERS_RPAREN_ON_NEXT_LINE.getTitle())
            .section(PyCodeStyleLocalize.sectionParenthesizedTuples())
            .build();

    public static final CodeStyleProperty<WrapType> DICT_WRAPPING = GROUP.choice("DICT_WRAPPING", CodeStyleChoices.WRAP)
        .title(PyCodeStyleLocalize.sectionDictionaryLiterals())
        .section(PyCodeStyleLocalize.sectionDictionaryLiterals())
        .defaultValue(WrapType.NORMAL)
        .build();

    public static final CodeStyleProperty<Boolean> DICT_NEW_LINE_AFTER_LEFT_BRACE = GROUP.bool("DICT_NEW_LINE_AFTER_LEFT_BRACE")
        .title(StandardCodeStyle.ARRAY_INITIALIZER_LBRACE_ON_NEXT_LINE.getTitle())
        .section(PyCodeStyleLocalize.sectionDictionaryLiterals())
        .build();

    public static final CodeStyleProperty<Boolean> DICT_NEW_LINE_BEFORE_RIGHT_BRACE =
        GROUP.bool("DICT_NEW_LINE_BEFORE_RIGHT_BRACE")
            .title(StandardCodeStyle.ARRAY_INITIALIZER_RBRACE_ON_NEXT_LINE.getTitle())
            .section(PyCodeStyleLocalize.sectionDictionaryLiterals())
            .build();

    public static final CodeStyleProperty<Boolean> ALIGN_CONSECUTIVE_ASSIGNMENTS = GROUP.bool("ALIGN_CONSECUTIVE_ASSIGNMENTS")
        .title(PyCodeStyleLocalize.optionAlignConsecutiveAssignments())
        .section(StandardCodeStyle.ASSIGNMENT_WRAP.getSection())
        .build();

    // imports

    public static final CodeStyleProperty<Boolean> OPTIMIZE_IMPORTS_SORT_IMPORTS = GROUP.bool("OPTIMIZE_IMPORTS_SORT_IMPORTS")
        .title(PyCodeStyleLocalize.optionOptimizeImportsSortImports())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> OPTIMIZE_IMPORTS_SORT_NAMES_IN_FROM_IMPORTS =
        GROUP.bool("OPTIMIZE_IMPORTS_SORT_NAMES_IN_FROM_IMPORTS")
            .title(PyCodeStyleLocalize.optionOptimizeImportsSortNamesInFromImports())
            .enabledWhen(PyCodeStyle::areImportsSorted, false, PyCodeStyleLocalize.reasonImportsAreNotSorted())
            .build();

    /**
     * It has an effect without the sorting too, like the case below: both tell where a new import is added.
     */
    public static final CodeStyleProperty<Boolean> OPTIMIZE_IMPORTS_SORT_BY_TYPE_FIRST =
        GROUP.bool("OPTIMIZE_IMPORTS_SORT_BY_TYPE_FIRST")
            .title(PyCodeStyleLocalize.optionOptimizeImportsSortByTypeFirst())
            .defaultValue(true)
            .build();

    public static final CodeStyleProperty<Boolean> OPTIMIZE_IMPORTS_CASE_INSENSITIVE_ORDER =
        GROUP.bool("OPTIMIZE_IMPORTS_CASE_INSENSITIVE_ORDER")
            .title(PyCodeStyleLocalize.optionOptimizeImportsCaseInsensitiveOrder())
            .build();

    public static final CodeStyleProperty<Boolean> OPTIMIZE_IMPORTS_JOIN_FROM_IMPORTS_WITH_SAME_SOURCE =
        GROUP.bool("OPTIMIZE_IMPORTS_JOIN_FROM_IMPORTS_WITH_SAME_SOURCE")
            .title(PyCodeStyleLocalize.optionOptimizeImportsJoinFromImports())
            .section(PyCodeStyleLocalize.sectionFromImportsStructure())
            .build();

    public static final CodeStyleProperty<Boolean> OPTIMIZE_IMPORTS_ALWAYS_SPLIT_FROM_IMPORTS =
        GROUP.bool("OPTIMIZE_IMPORTS_ALWAYS_SPLIT_FROM_IMPORTS")
            .title(PyCodeStyleLocalize.optionOptimizeImportsAlwaysSplitFromImports())
            .section(PyCodeStyleLocalize.sectionFromImportsStructure())
            .enabledWhen(PyCodeStyle::areImportsNotJoined, false, PyCodeStyleLocalize.reasonImportsAreJoined())
            .build();

    // other

    public static final CodeStyleProperty<PyDictAlignment> DICT_ALIGNMENT = GROUP.choice("DICT_ALIGNMENT", DICT_ALIGNMENTS)
        .title(PyCodeStyleLocalize.optionDictAlignment())
        .build();

    public static final CodeStyleProperty<Boolean> BLANK_LINE_AT_FILE_END = GROUP.bool("BLANK_LINE_AT_FILE_END")
        .title(PyCodeStyleLocalize.optionBlankLineAtFileEnd())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> FORMAT_INJECTED_FRAGMENTS = GROUP.bool("FORMAT_INJECTED_FRAGMENTS")
        .title(PyCodeStyleLocalize.optionFormatInjectedFragments())
        .section(PyCodeStyleLocalize.sectionInjectedFragments())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> ADD_INDENT_INSIDE_INJECTIONS = GROUP.bool("ADD_INDENT_INSIDE_INJECTIONS")
        .title(PyCodeStyleLocalize.optionAddIndentInsideInjections())
        .section(PyCodeStyleLocalize.sectionInjectedFragments())
        .build();

    private PyCodeStyle() {
    }

    /**
     * @return the code style for the file
     */
    public static CodeStyleValues of(PsiFile file) {
        return of(CodeStyle.getSettings(file));
    }

    public static CodeStyleValues of(CodeStyleSettings settings) {
        return settings.getValues(PythonLanguage.INSTANCE);
    }

    private static boolean areImportsSorted(CodeStyleValues values) {
        return values.get(OPTIMIZE_IMPORTS_SORT_IMPORTS);
    }

    private static boolean areImportsNotJoined(CodeStyleValues values) {
        return !values.get(OPTIMIZE_IMPORTS_JOIN_FROM_IMPORTS_WITH_SAME_SOURCE);
    }
}
