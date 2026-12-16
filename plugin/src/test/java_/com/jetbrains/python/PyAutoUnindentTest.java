package com.jetbrains.python;

import com.jetbrains.python.fixtures.PyTestCase;
import consulo.application.WriteAction;
import consulo.language.editor.completion.CompletionType;
import consulo.language.editor.completion.lookup.LookupElement;
import consulo.language.psi.PsiFile;

/**
 * Checks auto-unindenting of 'else' and friends.
 * @author dcheryasov
 * @since 2010-03-05
 */
public abstract class PyAutoUnindentTest extends PyTestCase {

  public void testSingleElse() throws Exception{
    doTypingTest();
  }

  public void testNestedElse() throws Exception{
    doTypingTest();
  }

  public void testMisplacedElse() throws Exception{
    doTypingTest();
  }

  public void testSimpleElif() throws Exception{
    doTypingTest();
  }

  public void testInnerElif() throws Exception{
    doTypingTest();
  }

  public void testSimpleExcept() throws Exception{
    doTypingTest();
  }

  public void testSimpleFinally() throws Exception{
    doTypingTest();
  }

  public void testNestedFinally() throws Exception{
    doTypingTest();
  }

  /* does not complete keywords
  public void testNestedFinallyCompleted() throws Exception{
    doCompletionTest();
  }
  */



  private void doTypingTest() throws Exception {
    String testName = "editing/" + getTestName(true);
    myFixture.configureByFile(testName + ".py");
    doTyping(':');
    myFixture.checkResultByFile(testName + ".after.py");
  }

  private void doTyping(final char character) {
    final int offset = myFixture.getEditor().getCaretModel().getOffset();
    PsiFile file = WriteAction.compute(() -> {
      myFixture.getEditor().getCaretModel().moveToOffset(offset);
      myFixture.type(character);
      return myFixture.getFile();
    });
  }

  private void doCompletionTest() throws Exception {
    String testName = "editing/" + getTestName(true);
    myFixture.configureByFile(testName + ".py");
    LookupElement[] variants = myFixture.complete(CompletionType.SMART);
    myFixture.checkResultByFile(testName + ".after.py");
  }

}
