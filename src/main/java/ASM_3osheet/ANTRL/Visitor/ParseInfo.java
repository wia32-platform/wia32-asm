// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import ASM_3osheet.ANTRL.PathVariable.CustomPathListener;
import ASM_3osheet.ANTRL.PathVariable.PathVariableLexer;
import ASM_3osheet.ANTRL.PathVariable.PathVariableParser;

public class ParseInfo {

    public ParseInfo()
    {

    }

    public CustomPathListener  GetPath(String TextCodes,String path)
    {

                    CharStream input = CharStreams.fromString(path);
                    PathVariableLexer lexer = new PathVariableLexer(input);
                    CommonTokenStream tokens = new CommonTokenStream(lexer);
                    PathVariableParser parser = new PathVariableParser(tokens);

                    ParseTree types = parser.path();
                    ParseTreeWalker walker = new ParseTreeWalker();

                    CustomPathListener listvarcustomlist = new CustomPathListener(TextCodes);
                    walker.walk(listvarcustomlist, types);

                    return listvarcustomlist;

    }

}
