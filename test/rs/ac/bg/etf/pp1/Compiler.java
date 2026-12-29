package rs.ac.bg.etf.pp1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.apache.log4j.xml.DOMConfigurator;

import java_cup.runtime.Symbol;
import rs.ac.bg.etf.pp1.ast.Program;
import rs.ac.bg.etf.pp1.util.Log4JUtils;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;


public class Compiler {

	static {
		DOMConfigurator.configure(Log4JUtils.instance().findLoggerConfigFile());
		Log4JUtils.instance().prepareLogFile(Logger.getRootLogger());
	}
	
	public static void main(String[] args) throws Exception{
		Logger log = Logger.getLogger(Compiler.class);
		
		Reader br = null;
		try {
			File sourceCode = new File("test/program.mj");
			log.info("Compiling source file: " + sourceCode.getAbsolutePath());
			
			br = new BufferedReader(new FileReader(sourceCode));
			Yylex lexer = new Yylex(br);
			
			//Formiranje AST
			MJParser p = new MJParser(lexer);
	        Symbol s = p.parse();  //pocetak parsiranja
	        
	        Program prog = (Program)(s.value); 
	        
			// Ispis AST
			log.info(prog.toString(""));
			log.info("===================================");
			
			//Inicijalizacija tabele simbola
			Tab.init();
			//Dodavanje boolType
			Struct boolType=new Struct(Struct.Bool);
			Obj boolObj = Tab.insert(Obj.Type, "bool", boolType);
			boolObj.setAdr(-1);
			boolObj.setLevel(-1);
			//Dodavanje setType
			Struct setType=new Struct(Struct.Enum);
			Obj setObj = Tab.insert(Obj.Type, "set", setType);
			setType.setElementType(Tab.intType);
			setObj.setAdr(-1);
			setObj.setLevel(-1);
			//Za ord, chr i len:
			List<String> methods = new ArrayList<>();
			methods.add("ord");
			methods.add("chr");
			methods.add("len");
			for(String methodName: methods) {
				for(Obj param: Tab.find(methodName).getLocalSymbols()) {
					param.setFpPos(1);
				}
			}
			//Dodavanje metode add u tabelu simbola
			
			Obj addMeth = Tab.insert(Obj.Meth, "add", Tab.noType);
			Tab.openScope();
			Obj paramA=Tab.insert(Obj.Var, "a", setType);
			paramA.setFpPos(0);
			Obj paramB = Tab.insert(Obj.Var, "b", Tab.intType);
			paramB.setFpPos(1);
			Tab.chainLocalSymbols(addMeth);
			Tab.closeScope();
			addMeth.setLevel(2);
			
			//Dodavanje metode addAll u tabelu simbola
			Obj addAllMeth=Tab.insert(Obj.Meth, "addAll", Tab.noType);
			Tab.openScope();
			Obj paramAA=Tab.insert(Obj.Var, "a",setType);
			paramAA.setFpPos(0);
			Struct intArrayType = new Struct(Struct.Array, Tab.intType);
			Obj paramBB=Tab.insert(Obj.Var, "b", intArrayType);
			paramBB.setFpPos(1);
			Tab.chainLocalSymbols(addAllMeth);
			Tab.closeScope();
			addAllMeth.setLevel(2);
			
			
			
			//Semanticka analiza
			SemAnalyzer sa = new SemAnalyzer();
			prog.traverseBottomUp(sa);
			
			//Ispis tabele simbola
			log.info("===================================");
			Tab.dump();
			
			if(!p.errorDetected && sa.passed()) {
				//Generisanje koda
				File objFile = new File("test/program.obj");
				if(objFile.exists()) objFile.delete();
				
				CodeGenerator cg = new CodeGenerator();
				prog.traverseBottomUp(cg);
				Code.dataSize=sa.nVars;
				Code.mainPc= cg.getmainPc();
				Code.write(new FileOutputStream(objFile));
			
				log.info("Parsiranje uspesno zavrseno!");
			}else {
				log.error("Parsiranje nije uspesno zavrseno!");
			}
				
		} 
		finally {
			if (br != null) try { br.close(); } catch (IOException e1) { log.error(e1.getMessage(), e1); }
		}

	}

}
