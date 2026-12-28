// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Preprocessor;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CommonToken;
import org.antlr.v4.runtime.CommonTokenFactory;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.TokenSource;
import org.antlr.v4.runtime.misc.Pair;

import ASM_3osheet.Compile.CompileException;

public final class LineMapping {

    private LineMapping() { }

    public static void attach(Lexer lexer, Preprocessor.Result pre) {
        lexer.setTokenFactory(new CommonTokenFactory() {
            @Override
            public CommonToken create(Pair<TokenSource, CharStream> source, int type, String text,
                                      int channel, int start, int stop, int line, int charPositionInLine) {
                return super.create(source, type, text, channel, start, stop,
                        pre.originalLine(line), charPositionInLine);
            }
        });
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> r, Object sym, int line, int col,
                                    String msg, RecognitionException e) {
                throw new CompileException("line " + pre.originalLine(line) + ":" + col + " " + msg);
            }
        });
    }

    public static void attach(Parser parser) {
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> r, Object sym, int line, int col,
                                    String msg, RecognitionException e) {
                throw new CompileException("line " + line + ":" + col + " " + msg);
            }
        });
    }
}
