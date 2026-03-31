import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Lexer {
    private static final String KEYWORDS = "if|else|while|int|return";
    private static final String TOKEN_SPECIFICATION = "[ \\t]+|(?<NUMBER>\\d+)|(?<IDENT>[a-zA-Z_][a-zA-Z_0-9]*)|(?<ASSIGN>:=)|(?<OP>[+\\-*/()<>=!;])|(?<KEYWORD>" + KEYWORDS + ")";

    private final String input;
    private final List<Token> tokens;

    public Lexer(String input) {
        this.input = input;
        this.tokens = new ArrayList<>();
    }

    public List<Token> tokenize() {
        Pattern tokenPatterns = Pattern.compile(TOKEN_SPECIFICATION);
        Matcher matcher = tokenPatterns.matcher(input);

        while (matcher.find()) {
            if (matcher.group("NUMBER") != null) {
                tokens.add(new Token(TokenType.NUMBER, matcher.group("NUMBER")));
            } else if (matcher.group("IDENT") != null) {
                tokens.add(new Token(TokenType.IDENT, matcher.group("IDENT")));
            } else if (matcher.group("ASSIGN") != null) {
                tokens.add(new Token(TokenType.ASSIGN, matcher.group("ASSIGN")));
            } else if (matcher.group("OP") != null) {
                tokens.add(new Token(TokenType.OP, matcher.group("OP")));
            } else if (matcher.group("KEYWORD") != null) {
                tokens.add(new Token(TokenType.KEYWORD, matcher.group("KEYWORD")));
            }
        }
        return tokens;
    }
}

class Token {
    public final TokenType type;
    public final String value;

    public Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    @Override
    public String toString() {
        return "Token{" + "type=" + type + ", value='" + value + '\'' + '}';
    }
}

enum TokenType {
    NUMBER, IDENT, ASSIGN, OP, KEYWORD
}
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int currentTokenIndex;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.currentTokenIndex = 0;
    }

    public ASTNode parse() {
        return parseProgram();
    }

    private ASTNode parseProgram() {
        ASTNode program = new ASTNode("Program");
        while (currentTokenIndex < tokens.size()) {
            program.addChild(parseStatement());
        }
        return program;
    }

    private ASTNode parseStatement() {
        Token currentToken = tokens.get(currentTokenIndex);
        if (currentToken.type == TokenType.KEYWORD) {
            if (currentToken.value.equals("int")) {
                return parseVariableDeclaration();
            } else if (currentToken.value.equals("if")) {
                return parseIfStatement();
            } else if (currentToken.value.equals("while")) {
                return parseWhileStatement();
            }
        } else if (currentToken.type == TokenType.IDENT) {
            return parseAssignment();
        }
        throw new RuntimeException("Unexpected token: " + currentToken);
    }

    private ASTNode parseVariableDeclaration() {
        ASTNode declaration = new ASTNode("VariableDeclaration");
        declaration.addChild(new ASTNode("Type", tokens.get(currentTokenIndex).value));
        currentTokenIndex++;
        declaration.addChild(new ASTNode("Ident", tokens.get(currentTokenIndex).value));
        currentTokenIndex++;
        return declaration;
    }

    private ASTNode parseAssignment() {
        ASTNode assignment = new ASTNode("Assignment");
        assignment.addChild(new ASTNode("Ident", tokens.get(currentTokenIndex).value));
        currentTokenIndex++;
        match(TokenType.ASSIGN);
        assignment.addChild(parseExpression());
        return assignment;
    }

    private ASTNode parseIfStatement() {
        ASTNode ifStatement = new ASTNode("IfStatement");
        match(TokenType.KEYWORD, "if");
        match(TokenType.OP, "(");
        ifStatement.addChild(parseExpression());
        match(TokenType.OP, ")");
        ifStatement.addChild(parseStatement());
        if (currentTokenIndex < tokens.size() && tokens.get(currentTokenIndex).value.equals("else")) {
            match(TokenType.KEYWORD, "else");
            ifStatement.addChild(parseStatement());
        }
        return ifStatement;
    }

    private ASTNode parseWhileStatement() {
        ASTNode whileStatement = new ASTNode("WhileStatement");
        match(TokenType.KEYWORD, "while");
        match(TokenType.OP, "(");
        whileStatement.addChild(parseExpression());
        match(TokenType.OP, ")");
        whileStatement.addChild(parseStatement());
        return whileStatement;
    }

    private ASTNode parseExpression() {
        ASTNode expression = new ASTNode("Expression");
        expression.addChild(parseTerm());
        while (currentTokenIndex < tokens.size() && (tokens.get(currentTokenIndex).value.equals("+") || tokens.get(currentTokenIndex).value.equals("-"))) {
            expression.addChild(new ASTNode("Op", tokens.get(currentTokenIndex).value));
            currentTokenIndex++;
            expression.addChild(parseTerm());
        }
        return expression;
    }

    private ASTNode parseTerm() {
        ASTNode term = new ASTNode("Term");
        term.addChild(parseFactor());
        while (currentTokenIndex < tokens.size() && (tokens.get(currentTokenIndex).value.equals("*") || tokens.get(currentTokenIndex).value.equals("/"))) {
            term.addChild(new ASTNode("Op", tokens.get(currentTokenIndex).value));
            currentTokenIndex++;
            term.addChild(parseFactor());
        }
        return term;
    }

    private ASTNode parseFactor() {
        Token currentToken = tokens.get(currentTokenIndex);
        if (currentToken.type == TokenType.NUMBER) {
            ASTNode factor = new ASTNode("Number", currentToken.value);
            currentTokenIndex++;
            return factor;
        } else if (currentToken.type == TokenType.IDENT) {
            ASTNode factor = new ASTNode("Ident", currentToken.value);
            currentTokenIndex++;
            return factor;
        } else if (currentToken.value.equals("(")) {
            match(TokenType.OP, "(");
            ASTNode factor = parseExpression();
            match(TokenType.OP, ")");
            return factor;
        }
        throw new RuntimeException("Unexpected token: " + currentToken);
    }

    private void match(TokenType type, String value) {
        Token currentToken = tokens.get(currentTokenIndex);
        if (currentToken.type == type && currentToken.value.equals(value)) {
            currentTokenIndex++;
        } else {
            throw new RuntimeException("Unexpected token: " + currentToken);
        }
    }
}

class ASTNode {
    public String type;
    public String value;
    public List<ASTNode> children;

    public ASTNode(String type) {
        this.type = type;
        this.children = new ArrayList<>();
    }

    public ASTNode(String type, String value) {
        this.type = type;
        this.value = value;
        this.children = new ArrayList<>();
    }

    public void addChild(ASTNode child) {
        children.add(child);
    }

    @Override
    public String toString() {
        return "ASTNode{" + "type='" + type + '\'' + ", value='" + value + '\'' + ", children=" + children + '}';
    }
}
import java.io.FileOutputStream;
import java.io.IOException;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class CodeGenerator implements Opcodes {
    private ClassWriter classWriter;
    private MethodVisitor methodVisitor;

    public CodeGenerator() {
        classWriter = new ClassWriter(0);
        classWriter.visit(V1_8, ACC_PUBLIC, "SimpleLangCompiled", null, "java/lang/Object", null);
        methodVisitor = classWriter.visitMethod(ACC_PUBLIC + ACC_STATIC, "main", "([Ljava/lang/String;)V", null, null);
        methodVisitor.visitCode();
    }

    public void generateCode(ASTNode ast) {
        for (ASTNode child : ast.children) {
            generateStatement(child);
        }
        methodVisitor.visitInsn(RETURN);
        methodVisitor.visitMaxs(0, 0);
        methodVisitor.visitEnd();
    }

    private void generateStatement(ASTNode node) {
        switch (node.type) {
            case "VariableDeclaration":
                generateVariableDeclaration(node);
                break;
            case "Assignment":
                generateAssignment(node);
                break;
            case "IfStatement":
                generateIfStatement(node);
                break;
            case "WhileStatement":
                generateWhileStatement(node);
                break;
            default:
                throw new RuntimeException("Unexpected node type: " + node.type);
        }
    }

    private void generateVariableDeclaration(ASTNode node) {
        methodVisitor.visitVarInsn(ALOAD, 0);
        methodVisitor.visitLdcInsn(node.children.get(1).value);
        methodVisitor.visitInsn(ICONST_0);
        methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Integer", "valueOf", "(I)Ljava/lang/Integer;", false);
        methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/util/HashMap", "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false);
        methodVisitor.visitInsn(POP);
    }

    private void generateAssignment(ASTNode node) {
        methodVisitor.visitVarInsn(ALOAD, 0);
        methodVisitor.visitLdcInsn(node.children.get(0).value);
        generateExpression(node.children.get(1));
        methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/util/HashMap", "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false);
        methodVisitor.visitInsn(POP);
    }

    private void generateIfStatement(ASTNode node) {
        Label elseLabel = new Label();
        Label endLabel = new Label();
        generateExpression(node.children.get(0));
        methodVisitor.visitJumpInsn(IFEQ, elseLabel);
        generateStatement(node.children.get(1));
        methodVisitor.visitJumpInsn(GOTO, endLabel);
        methodVisitor.visitLabel(elseLabel);
        if (node.children.size() > 2) {
            generateStatement(node.children.get(2));
        }
        methodVisitor.visitLabel(endLabel);
    }

    private void generateWhileStatement(ASTNode node) {
        Label startLabel = new Label();
        Label endLabel = new Label();
        methodVisitor.visitLabel(startLabel);
        generateExpression(node.children.get(0));
        methodVisitor.visitJumpInsn(IFEQ, endLabel);
        generateStatement(node.children.get(1));
        methodVisitor.visitJumpInsn(GOTO, startLabel);
        methodVisitor.visitLabel(endLabel);
    }

    private void generateExpression(ASTNode node) {
        for (ASTNode child : node.children) {
            if (child.type.equals("Number")) {
                methodVisitor.visitLdcInsn(Integer.parseInt(child.value));
            } else if (child.type.equals("Ident")) {
                methodVisitor.visitVarInsn(ALOAD, 0);
                methodVisitor.visitLdcInsn(child.value);
                methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/util/HashMap", "get", "(Ljava/lang/Object;)Ljava/lang/Object;", false);
                methodVisitor.visitTypeInsn(CHECKCAST, "java/lang/Integer");
                methodVisitor.visitMethodInsn(INVOKEVIRTUAL, "java/lang/Integer", "intValue", "()I", false);
            } else if (child.type.equals("Op")) {
                if (child.value.equals("+")) {
                    methodVisitor.visitInsn(IADD);
                } else if (child.value.equals("-")) {
                    methodVisitor.visitInsn(ISUB);
                } else if (child.value.equals("*")) {
                    methodVisitor.visitInsn(IMUL);
                } else if (child.value.equals("/")) {
                    methodVisitor.visitInsn(IDIV);
                }
            } else {
                generateExpression(child);
            }
        }
    }

    public void writeToFile(String fileName) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            fos.write(classWriter.toByteArray());
        }
    }
}
import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String sourceCode = "int x = 10;\nif (x > 5) { x = x + 1; } else { x = x - 1; }\nwhile (x > 0) { x = x - 1; }";

        Lexer lexer = new Lexer(sourceCode);
        List<Token> tokens = lexer.tokenize();

        Parser parser = new Parser(tokens);
        ASTNode ast = parser.parse();

        CodeGenerator codeGenerator = new CodeGenerator();
        codeGenerator.generateCode(ast);

        try {
            codeGenerator.writeToFile("SimpleLangCompiled.class");
            System.out.println("Compilation successful!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}