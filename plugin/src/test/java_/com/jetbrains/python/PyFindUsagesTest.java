package com.jetbrains.python;

import com.jetbrains.python.fixtures.PyTestCase;
import com.jetbrains.python.psi.LanguageLevel;
import consulo.annotation.access.RequiredReadAction;
import consulo.codeInsight.TargetElementUtilEx;
import consulo.language.editor.TargetElementUtil;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.usage.UsageInfo;

import java.util.*;

/**
 * @author yole
 */
public abstract class PyFindUsagesTest extends PyTestCase {
    public void testInitUsages() {   // PY-292
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/InitUsages.py");
        assertEquals(1, usages.size());
    }

    @RequiredReadAction
    public void testClassUsages() {   // PY-774
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/ClassUsages.py");
        assertUsages(usages, "c = <caret>Cow()");
    }

    public void testReassignedLocalUsages() { // PY-527
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/ReassignedLocalUsages.py");
        assertEquals(3, usages.size());
    }

    public void testImplicitlyResolvedUsages() {
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/ImplicitlyResolvedUsages.py");
        assertEquals(1, usages.size());
    }

    public void testQualifiedVsUnqualifiedUsages() {  // PY-939
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/QualifiedVsUnqualifiedUsages.py");
        assertEquals(1, usages.size());
    }

    public void testGlobalUsages() { // PY-1167
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/GlobalUsages.py");
        assertEquals(4, usages.size());
    }

    public void testGlobalUsages2() { // PY-1167
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/GlobalUsages2.py");
        assertEquals(3, usages.size());
    }

    @RequiredReadAction
    public void testNonGlobalUsages() { // PY-1179
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/NonGlobalUsages.py");
        assertUsages(usages, "<caret>a = 0");
    }

    @RequiredReadAction
    public void testLambdaParameter() {
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/LambdaParameter.py");
        assertUsages(usages, "<caret>parm+1");
    }

    @RequiredReadAction
    public void testUnresolvedClassInit() {   // PY-1450
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/UnresolvedClassInit.py");
        assertUsages(usages);
    }

    @RequiredReadAction
    public void testImports() {  // PY-1514
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/Imports.py");
        assertUsages(usages, "import <caret>re", "<caret>re.compile");
    }

    @RequiredReadAction
    public void testNestedFunctions() {  // PY-3118
        Collection<UsageInfo> usages = doTest();
        assertUsages(usages, "<caret>bar = {}", "<caret>bar = []", "enumerate(<caret>bar)");
    }

    private Collection<UsageInfo> doTest() {
        return myFixture.testFindUsages("findUsages/" + getTestName(false) + ".py");
    }

    @RequiredReadAction
    private void assertUsages(Collection<UsageInfo> usages, String... usageTexts) {
        assertEquals(usageTexts.length, usages.size());
        List<UsageInfo> sortedUsages = new ArrayList<>(usages);
        sortedUsages.sort(Comparator.comparingInt(u -> u.getElement().getTextRange().getStartOffset()));
        for (int i = 0; i < usageTexts.length; i++) {
            assertSameUsage(usageTexts[i], sortedUsages.get(i));
        }
    }

    @RequiredReadAction
    private void assertSameUsage(String usageText, UsageInfo usageInfo) {
        int pos = usageText.indexOf("<caret>");
        assert pos >= 0;
        usageText = usageText.replace("<caret>", "");
        int startIndex = usageInfo.getElement().getTextOffset() + usageInfo.getRangeInElement().getStartOffset() - pos;
        assertEquals(usageText, myFixture.getFile().getText().substring(startIndex, startIndex + usageText.length()));
    }

    public void testReassignedInstanceAttribute() {  // PY-4338
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/ReassignedInstanceAttribute.py");
        assertEquals(5, usages.size());
    }

    public void testReassignedClassAttribute() {  // PY-4338
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/ReassignedClassAttribute.py");
        assertEquals(6, usages.size());
    }

    @RequiredReadAction
    public void testWrappedMethod() { // PY-5458
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/WrappedMethod.py");
        assertUsages(
            usages,
            "MyClass.<caret>testMethod",
            "<caret>testMethod = staticmethod(testMethod)",
            "testMethod = staticmethod(<caret>testMethod)"
        );
    }

    // PY-7348
    public void testNamespacePackageUsages() {
        setLanguageLevel(LanguageLevel.PYTHON33);
        try {
            Collection<UsageInfo> usages = findMultiFileUsages("a.py");
            assertEquals(3, usages.size());
        }
        finally {
            setLanguageLevel(null);
        }
    }

    public void testNameShadowing() {  // PY-6241
        Collection<UsageInfo> usages = myFixture.testFindUsages("findUsages/NameShadowing.py");
        assertEquals(2, usages.size());
    }

    @RequiredReadAction
    private Collection<UsageInfo> findMultiFileUsages(String filename) {
        String testName = getTestName(false);
        myFixture.copyDirectoryToProject("findUsages/" + testName, "");
        PsiDocumentManager.getInstance(myFixture.getProject()).commitAllDocuments();
        myFixture.configureFromTempProjectFile(filename);
        PsiElement element = TargetElementUtil.findTargetElement(
            myFixture.getEditor(),
            Set.of(TargetElementUtilEx.ELEMENT_NAME_ACCEPTED, TargetElementUtilEx.REFERENCED_ELEMENT_ACCEPTED)
        );
        assertNotNull(element);
        return myFixture.findUsages(element);
    }
}
