// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial

package ASM_3osheet.ANTRL.PathVariable;

import java.util.ArrayList;
import java.util.List;

public class CustomPathListener extends PathVariableBaseListener {

    public List<PathItem> pathItems = new ArrayList<>();

    public String TextCodes;

    public CustomPathListener(String TextCodes)
    {
              this.TextCodes = TextCodes;
    }

    @Override
    public void enterPath(PathVariableParser.PathContext ctx) {
        String root = ctx.IDENTIFIER().getText();
        pathItems.add(new PathItem(root));
    }

    @Override
    public void exitPathTail(PathVariableParser.PathTailContext ctx) {
        if (ctx.IDENTIFIER() != null) {
            String name = ctx.IDENTIFIER().getText();
            pathItems.add(new PathItem(name));
        }
    }

    @Override
    public void exitIndex(PathVariableParser.IndexContext ctx) {
        if (ctx.INT() != null) {
            int idx = Integer.parseInt(ctx.INT().getText());
            pathItems.add(new PathItem(idx));
        }
        else if (ctx.STRING_LITERAL() != null) {
            String str = ctx.STRING_LITERAL().getText();
            pathItems.add(new PathItem(str));
        }
    }
}
