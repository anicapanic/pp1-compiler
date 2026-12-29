package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemAnalyzer extends VisitorAdaptor {
	
	private boolean errorDetected = false;
	Logger log = Logger.getLogger(getClass());
	private Obj currentProgram;
	private Struct currentType;
	private int constant;
	private Struct constantType;
	private Struct boolType= Tab.find("bool").getType();
	private Struct setType= Tab.find("set").getType();
	private Obj mainMethod;
	private Obj currentMethod;
	private boolean returnHappened;
	private int loopCnt=0;
	int nVars;

	
	
	
	//LOG MESSAGES
	public void report_error(String message, SyntaxNode info) {
		errorDetected = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null)? 0:info.getLine();
		if(line!=0)
			msg.append(" na liniji ").append(line);
		log.error(msg.toString());
	}
	
	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null)? 0: info.getLine();
		if(line!=0)
			msg.append(" na liniji ").append(line);
		log.info(msg.toString());
	}
	
	public boolean passed() {
		return !errorDetected;
	}
	
	//SEMANTIC PASS CODE
	
	@Override
	public void visit(ProgramName programName){
		currentProgram = Tab.insert(Obj.Prog, programName.getI1(), Tab.noType);
		Tab.openScope();
	}
	
	@Override
	public void visit(Program program) {
		nVars = Tab.currentScope().getnVars();
		Tab.chainLocalSymbols(currentProgram);
		Tab.closeScope();
		currentProgram = null;
		
		if(mainMethod == null || mainMethod.getLevel() > 0)
			report_error("Program nema adekvatnu main metodu", program);
	}
	
	
	//CONST DECLARATIONS
	@Override
	public void visit(ConstDecl constDecl) {
		Obj conObj = Tab.find(constDecl.getI1());
		if(conObj != Tab.noObj) {
			report_error("Dvostruka definicija konstante: "+constDecl.getI1(), constDecl);
		}else {
			if(constantType.equals(currentType)) {
				conObj = Tab.insert(Obj.Con, constDecl.getI1(), currentType);
				conObj.setAdr(constant);
				report_info("Detektovana simbolicka konstanta: "+constDecl.getI1()+", kind = "+conObj.getKind(), constDecl);
			}else {
				report_error("Neadekvatna dodlea konstanti: "+constDecl.getI1(), constDecl);
			}
		}
	}
	
	@Override
	public void visit(NumCharBoolConst_n constant_n) {
		constant=constant_n.getN1();
		constantType = Tab.intType;
	}
	
	@Override
	public void visit(NumCharBoolConst_c constant_c) {
		constant=constant_c.getC1();
		constantType = Tab.charType;
	}
	
	@Override
	public void visit(NumCharBoolConst_b constant_b) {
		constant=constant_b.getB1();
		constantType = boolType;
	}
	
	//VAR DECLARATIONS
	@Override
	public void visit(VarDecl_var varDecl_var) {
		Obj varObj = null;
		if (currentMethod == null)
			varObj = Tab.find(varDecl_var.getI1());
		else 
			varObj = Tab.currentScope.findSymbol(varDecl_var.getI1());
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDecl_var.getI1(), currentType);
			//detektovanje koriscenih simbola
			if(currentMethod == null) {
				report_info("Detektovana globalna promenljiva: "+ varDecl_var.getI1() + ", kind = "+varObj.getKind(), varDecl_var);
			}else {
				report_info("Detektovana lokalna promenljiva: "+ varDecl_var.getI1() + ", kind = "+varObj.getKind(), varDecl_var);
			}
		}else {
			report_error("Dvostruka definicija promenljive: "+varDecl_var.getI1(), varDecl_var);
		}
	}
	
	@Override
	public void visit(VarDecl_array varDecl_array) {
		Obj varObj = null;
		if (currentMethod == null)
			varObj = Tab.find(varDecl_array.getI1());
		else 
			varObj = Tab.currentScope.findSymbol(varDecl_array.getI1());
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDecl_array.getI1(), new Struct(Struct.Array,currentType));
			//detektovanje koriscenih simbola
			if(currentMethod == null) {
				report_info("Detektovana globalna promenljiva niz: "+ varDecl_array.getI1() + ", kind = "+varObj.getKind(), varDecl_array);
			}else {
				report_info("Detektovana lokalna promenljiva niz: "+ varDecl_array.getI1() + ", kind = "+varObj.getKind(), varDecl_array);
			}
		}else {
			report_error("Dvostruka definicija promenljive: "+varDecl_array.getI1(), varDecl_array);
		}
	}
	
	
	//METHOD DECLARATIONS
	@Override
	public void visit(MethTypeAndName_void meth) {
		meth.obj = currentMethod = Tab.insert(Obj.Meth, meth.getI1(), Tab.noType);
		Tab.openScope();
		if(meth.getI1().equalsIgnoreCase("main"))
			mainMethod  = currentMethod;
	}
	
	@Override
	public void visit(MethTypeAndName_type meth) {
		meth.obj = currentMethod = Tab.insert(Obj.Meth, meth.getI2(), currentType);
		Tab.openScope();
	}
	
	@Override
	public void visit(MethodDecl methodDecl) {
		Tab.chainLocalSymbols(currentMethod);
		Tab.closeScope();
		if(currentMethod.getType() != Tab.noType && !returnHappened) {
			report_error("Nije se desio iscekivan return metode "+currentMethod.getName(), methodDecl);
		}
		currentMethod = null;
		returnHappened = false;
	}
	
	
	//FORMPAR DECLARATIONS
	@Override
	public void visit(FormPar_var formPar_var) {
		Obj varObj = null;
		if (currentMethod == null)
			report_error("Semanticka greska u FormPar_var",formPar_var);
		else 
			varObj = Tab.currentScope.findSymbol(formPar_var.getI2());
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, formPar_var.getI2(), currentType);
			varObj.setFpPos(1);
			currentMethod.setLevel(currentMethod.getLevel()+1);
		}else {
			report_error("Dvostruka definicija formalnog parametra: "+formPar_var.getI2(), formPar_var);
		}
	}
	
	@Override
	public void visit(FormPar_array formPar_array) {
		Obj varObj = null;
		if (currentMethod == null)
			report_error("Semanticka greska u FormPar_array",formPar_array);
		else 
			varObj = Tab.currentScope.findSymbol(formPar_array.getI2());
		
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, formPar_array.getI2(), new Struct(Struct.Array,currentType));
			varObj.setFpPos(1);
			currentMethod.setLevel(currentMethod.getLevel()+1);
		}else {
			report_error("Dvostruka definicija formalnog parametra niz: "+formPar_array.getI2(), formPar_array);
		}
	}
	
	
	//CONTEXT CONDITIONS
	
	//Designator
	@Override
	public void visit(Designator_var des_var) {
		Obj varObj = Tab.find(des_var.getI1());
		if(varObj == Tab.noObj) {
			report_error("Nije definisana promenljiva: "+des_var.getI1(), des_var);
			des_var.obj=Tab.noObj;
		}else if(varObj.getKind() != Obj.Con && varObj.getKind() != Obj.Meth && varObj.getKind() != Obj.Var) {
			report_error("Neadekvatna promenljiva za ovu akciju: "+des_var.getI1(), des_var);
			des_var.obj=Tab.noObj;
		}
		else {
			des_var.obj=varObj;
			if(des_var.obj.getFpPos()>0) {
				report_info("Koriscenje form arg: "+des_var.obj.getName(),des_var);
			}
		}
	}
	
	@Override
	public void visit(DesignatorArrayName desArrName) {
		Obj arrObj = Tab.find(desArrName.getI1());
		if(arrObj == Tab.noObj) {
			report_error("Nije definisana promenljiva niza: "+desArrName.getI1(), desArrName);
			desArrName.obj=Tab.noObj;
		}else if(arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array && arrObj.getType() != setType) {
			report_error("Neadekvatna promenljiva niza za ovu akciju: "+desArrName.getI1(), desArrName);
			desArrName.obj=Tab.noObj;
		} 
		else {
			desArrName.obj=arrObj;
			if(desArrName.obj.getFpPos()>0) {
				report_info("Koriscenje form arg: "+desArrName.obj.getName(),desArrName);
			}
		}
	}
	
	@Override
	public void visit(Designator_elem des_elem) {
		Obj arrObj = des_elem.getDesignatorArrayName().obj;
		if(arrObj == Tab.noObj) {
			des_elem.obj=Tab.noObj;
		}else if(!des_elem.getExpr().struct.equals(Tab.intType)) {
			report_error("indeksiranje int niza sa ne int vrednostima", des_elem);
			des_elem.obj=Tab.noObj;
		}else {
			des_elem.obj=new Obj(Obj.Elem, arrObj.getName() + "[$]", arrObj.getType().getElemType());
			report_info("Pristup elementu niza: "+arrObj.getName()+", kind = "+arrObj.getKind(), des_elem);
		}
	}
	
	//FactorBase
	@Override
	public void visit(FactorBase_minus factorBase_minus) {
		Struct struct=factorBase_minus.getFactorBase().struct;
		
		if(struct != null && struct.equals(Tab.intType)) {
			factorBase_minus.struct=Tab.intType;
		}else {
			report_error("Negacija vrednosti koja nije Integer", factorBase_minus);
			factorBase_minus.struct=Tab.noType;
		}
	}
	
	
	@Override
	public void visit(FactorBase_nominus factorBase_nominus) {
		factorBase_nominus.struct=factorBase_nominus.getFactorBase().struct;
	}
	
	@Override
	public void visit(FactorBase_char fact_c) {
		fact_c.struct=Tab.charType;
	}
	
	@Override
	public void visit(FactorBase_bool fact_b) {
		fact_b.struct=boolType;
	}
	
	@Override
	public void visit(FactorBase_num fact_n) {
		fact_n.struct=Tab.intType;
	}
	
	@Override
	public void visit(FactorBase_des factDes) {
		factDes.struct = factDes.getDesignator().obj.getType();
	}
	
	@Override
	public void visit(FactorBase_meth factMeth) {
		if(factMeth.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Poziv necega sto nije metoda "+factMeth.getDesignator().obj.getName(), factMeth);
			factMeth.struct=Tab.noType;
			return;
		}else {
			report_info("Poziv metode: "+factMeth.getDesignator().obj.getName(),factMeth);
			
	        
			
			
			
			factMeth.struct=factMeth.getDesignator().obj.getType();
			List<Struct> fpList = new ArrayList<>();
			for (Obj local: factMeth.getDesignator().obj.getLocalSymbols()) {
				if(local.getKind()==Obj.Var && local.getLevel() ==1 && local.getFpPos()==1) {
					fpList.add(local.getType());
				}
			}
			ActParCnt cnt = new ActParCnt();
			factMeth.getActParList().traverseBottomUp(cnt);
			List<Struct> actParList = cnt.actParList;
			
			try {
				if(fpList.size() != actParList.size()) {
					throw new Exception("Greska u velicini");
				}
				for (int i=0; i<fpList.size(); i++) {
					Struct strfp = fpList.get(i);
					Struct strap = actParList.get(i);
					if(factMeth.getDesignator().obj.getName().equals("len") &&
							strap==setType && strfp.getKind() == Struct.Array) {
						continue;
					}
					
					if(!strap.compatibleWith(strfp)) {
						throw new Exception("Greska u tipovima");
					}
				}
			}catch(Exception e) {
				report_error("[" + e.getMessage()+"] parametara pri pozivu: "+factMeth.getDesignator().obj.getName(), factMeth);
				factMeth.struct=Tab.noType;
			}
			
			
		}
	}
	
	@Override
	public void visit(FactorBase_new factNew) {
		if(!factNew.getExpr().struct.equals(Tab.intType)) {
			report_error("Kreiranje niza sa velicinom koja nije int u FactorBase_new", factNew);
			factNew.struct=Tab.noType;
		}else {
			if(currentType.equals(setType)) {
				factNew.struct=setType;
			}else {
				factNew.struct=new Struct(Struct.Array,currentType);
			}
			
		}
	}
	
	@Override
	public void visit(FactorBase_expr factExpr) {
		factExpr.struct=factExpr.getExpr().struct;
	}
	
	@Override
	public void visit(MulopFactorList_f mulFactList_f) {
		mulFactList_f.struct=mulFactList_f.getFactor().struct;
	}
	
	@Override
	public void visit(MulopFactorList_m mulFactList_m) {
		Struct list = mulFactList_m.getMulopFactorList().struct;
		Struct fact= mulFactList_m.getFactor().struct;
		if(list.equals(Tab.intType) && fact.equals(Tab.intType)) {
			mulFactList_m.struct=Tab.intType;
		}else {
			report_error("Mulop vrednosti koje nisu int", mulFactList_m);
			mulFactList_m.struct=Tab.noType;
		}
	}
	
	@Override
	public void visit(Term term) {
		term.struct=term.getMulopFactorList().struct;
	}
	
	@Override
	public void visit(AddopTermList_term term) {
		term.struct=term.getTerm().struct;
	}
	
	
	@Override
	public void visit(AddopTermList_addop addopTermList) {
		Struct list = addopTermList.getAddopTermList().struct;
		Struct fact= addopTermList.getTerm().struct;
		if(list.equals(Tab.intType) && fact.equals(Tab.intType)) {
			addopTermList.struct=Tab.intType;
		}else {
			report_error("Addop vrednosti koje nisu int", addopTermList);
			addopTermList.struct=Tab.noType;
		}
	}
	
	@Override
	public void visit(Expr_term term) {
		term.struct=term.getAddopTermList().struct;
	}
	
	@Override
	public void visit(Expr_map exprMap) {
		Designator desLeft = exprMap.getDesignator();
		Designator desRight = exprMap.getDesignator1();
		
		//Provera da li je levi designator funkcija
		if(desLeft.obj.getKind() != Obj.Meth) {
			report_error("Levi designator " + desLeft.obj.getName() +" nije funkcija", exprMap);
			exprMap.struct=Tab.noType;
		}
		
		//Provera da li levi designator prima tacno jedan int parametar
		List<Struct> params = new ArrayList<>();
		for (Obj local: desLeft.obj.getLocalSymbols()) {
			if(local.getKind()==Obj.Var && local.getLevel() ==1 && local.getFpPos()==1) {
				params.add(local.getType());
			}
		}
		if(params.size()!= 1 || !params.get(0).equals(Tab.intType)) {
			report_error("Neispravan parametar funkcije: "+desLeft.obj.getName(), exprMap);
			exprMap.struct=Tab.noType;
		}
		//provera da li levi designator vraca int vrednost
		if(!desLeft.obj.getType().equals(Tab.intType)) {
			report_error("Designator: "+desLeft.obj.getName()+" ne vraca int vrednost", exprMap);
		}
		//Provera da je desni designator niz celobrojnih vrednosti
		
		if(!(desRight.obj.getType().getKind() == Struct.Array) || !desRight.obj.getType().getElemType().equals(Tab.intType)) {
			report_error("Desni designator: "+desRight.obj.getName()+" nije niz celobrojnih vrednosti", exprMap);
		}
		
		//postavim struct na tip koji funkcija vraca
		exprMap.struct=desLeft.obj.getType();
		
	}
	
	//DESIGNATOR STATEMENTS
	@Override
	public void visit(DesignatorStatement_a des) {
		int desKind = des.getDesignator().obj.getKind();
		Struct desType = des.getDesignator().obj.getType();
		Struct exprType = des.getExpr().struct;
		if(desKind != Obj.Var && desKind != Obj.Elem) {
			report_error("Dodela u neadekvatnu promenljivu: "+des.getDesignator().obj.getName(), des);
		}else if(!exprType.compatibleWith(desType)) {
			report_error("Nekompatibilne vrednosti za dodelu u: "+des.getDesignator().obj.getName(), des);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_inc desInc) {
		int desKind = desInc.getDesignator().obj.getKind();
		Struct desType = desInc.getDesignator().obj.getType();
		if(desKind != Obj.Var && desKind != Obj.Elem) {
			report_error("Inkrementiranje neadekvatne promenljive: "+desInc.getDesignator().obj.getName(), desInc);
		}else if(!desType.equals(Tab.intType)) {
			report_error("Inkrementiranje ne int promenljive: "+desInc.getDesignator().obj.getName(), desInc);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_dec desDec) {
		int desKind = desDec.getDesignator().obj.getKind();
		Struct desType = desDec.getDesignator().obj.getType();
		if(desKind != Obj.Var && desKind != Obj.Elem) {
			report_error("Dekrementiranje neadekvatne promenljive: "+desDec.getDesignator().obj.getName(), desDec);
		}else if(!desType.equals(Tab.intType)) {
			report_error("Dekrementiranje ne int promenljive: "+desDec.getDesignator().obj.getName(), desDec);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_meth desMeth) {
		if(desMeth.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Poziv necega sto nije metoda "+desMeth.getDesignator().obj.getName(), desMeth);
		}else {
			report_info("Poziv metode: "+desMeth.getDesignator().obj.getName(),desMeth);
			
			//SPECIJALNE PROVERE ZA add i addAll
	        if(desMeth.getDesignator().obj.getName().equals("add")) {
	            ActParCnt cnt = new ActParCnt();
	            desMeth.getActParList().traverseBottomUp(cnt);
	            List<Struct> actParList = cnt.actParList;
	            if(actParList.size() != 2 
	               || !actParList.get(0).equals(setType) 
	               || !actParList.get(1).equals(Tab.intType)) {
	                report_error("Nevalidni parametri za add (treba: set, int)", desMeth);
	            }
	            return;
	        }

	        if(desMeth.getDesignator().obj.getName().equals("addAll")) {
	            ActParCnt cnt = new ActParCnt();
	            desMeth.getActParList().traverseBottomUp(cnt);
	            List<Struct> actParList = cnt.actParList;
	            if(actParList.size() != 2 
	               || !actParList.get(0).equals(setType) 
	               || !(actParList.get(1).getKind() == Struct.Array 
	                    && actParList.get(1).getElemType().equals(Tab.intType))) {
	                report_error("Nevalidni parametri za addAll (treba: set, int[])", desMeth);
	            }
	            return;
	        }
	        
	        
	        //KRAJ SPECIJALNIH PROVERA
			String methName = desMeth.getDesignator().obj.getName();
			List<Struct> fpList = new ArrayList<>();
			for (Obj local: desMeth.getDesignator().obj.getLocalSymbols()) {
				if(local.getKind() == Obj.Var && local.getLevel() ==1 && local.getFpPos()==1) {
						fpList.add(local.getType());
						
				}	
			}
			
		
			ActParCnt cnt = new ActParCnt();
			desMeth.getActParList().traverseBottomUp(cnt);
			List<Struct> actParList = cnt.actParList;
			try {
				if(fpList.size() != actParList.size()) {
					throw new Exception("Greska u velicini");
				}
				for (int i=0; i<fpList.size(); i++) {
					Struct strfp = fpList.get(i);
					Struct strap = actParList.get(i);
					if(!strap.compatibleWith(strfp)) {
						throw new Exception("Greska u tipovima");
					}
				}
			}catch(Exception e){
				report_error("Nekompatibilnost parametara pri pozivu: "+desMeth.getDesignator().obj.getName(), desMeth);
			}
			
			
			
		} 
	}
	
	@Override
	public void visit(DesignatorStatement_set desSet) {
		Struct desLeftType = desSet.getDesignator().obj.getType();
		if(!desLeftType.equals(setType)) {
			report_error("Designator neterminal nije tipa set: "+desSet.getDesignator().obj.getName(), desSet);
		}
		//drugi deo proveren u setOpu
	}
	
	
	@Override
	public void visit(SetOperation setOp) {
		Designator desLeft = setOp.getDesignator();
		Designator desRight = setOp.getDesignator1();
		if(desLeft.obj == Tab.noObj || desRight.obj == Tab.noObj) {
			report_error("Nedeklarisan designator u set operaciji", setOp);
		}
		if(!desLeft.obj.getType().equals(setType) || !desRight.obj.getType().equals(setType)) {
			report_error("Designator neterminal/i nije/nisu tipa set: ", setOp);
		}
		
	}
	
	//STATEMENTS
	@Override
	public void visit(Statement_read stmtRead) {
		int kind = stmtRead.getDesignator().obj.getKind();
		Struct type = stmtRead.getDesignator().obj.getType();
		if(kind != Obj.Var && kind != Obj.Elem) {
			report_error("READ neadekvatne promenljive: "+stmtRead.getDesignator().obj.getName(), stmtRead);
		}else if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType)) {
			report_error("READ promenljive koja nije int, char ili bool: "+stmtRead.getDesignator().obj.getName(), stmtRead);
		}
	}
	
	@Override
	public void visit(Statement_printnum stmtPrint) {
		Struct type = stmtPrint.getExpr().struct;
		if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType) && !type.equals(setType)) {
			report_error("PRINT izraza koji nije int, char, bool ili set: ", stmtPrint);
		}
	}
	
	@Override
	public void visit(Statement_print stmtPrint) {
		Struct type = stmtPrint.getExpr().struct;
		if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType) && !type.equals(setType)) {
			report_error("PRINT izraza koji nije int, char, bool ili set: ", stmtPrint);
		}
	}
	
	@Override
	public void visit(Statement_ret stmtRet) {
		returnHappened = true;
		if(currentMethod.getType() != Tab.noType) {
			report_error("Nije void metoda: "+currentMethod.getName(), stmtRet);
		}
	}
	
	@Override
	public void visit(Statement_retexpr stmtExprRet) {
		returnHappened = true;
		Struct exprType = stmtExprRet.getExpr().struct;
		Struct methodType = currentMethod.getType();
		if(!methodType.equals(exprType)) {
			report_error("Tip povratne vrednosti se ne podudara sa tipom metode: "+currentMethod.getName(), stmtExprRet);
		}
	}
	
	@Override
	public void visit(DoNonterminal d) {
		loopCnt++;
	}
	
	@Override 
	public void visit(Statement_dowhile stmt_dowhile) {
		loopCnt--;
	}
	
	@Override 
	public void visit(Statement_dowhilecon stmt_dowhile) {
		loopCnt--;
	}
	
	@Override 
	public void visit(Statement_dowhilecondes stmt_dowhile) {
		loopCnt--;
	}
	
	@Override
	public void visit(Statement_break stmt_Break) {
		if(loopCnt==0) {
			report_error("Pozivanje break-a van petlje", stmt_Break);
		}
	}
	
	@Override
	public void visit(Statement_continue stmt_Continue) {
		if(loopCnt==0) {
			report_error("Pozivanje continue van petlje", stmt_Continue);
		}
	}
	
	//CONDITIONS
	
	@Override
	public void visit(CondFact_exprelop cond) {
		Struct type1 = cond.getExpr().struct;
		Struct type2 = cond.getExpr1().struct;
		if(!type1.compatibleWith(type2)) {
			report_error("Izrazi nisu kompatibilni", cond);
			cond.struct=Tab.noType;
		}else {
			if(type1.getKind() == Struct.Array && type2.getKind() == Struct.Array) {
				if(cond.getRelop() instanceof Relop_equalto || cond.getRelop() instanceof Relop_notequalto) {
					cond.struct=boolType;
				}else {
					report_error("Neadekvatno poredjenje nizova", cond);
					cond.struct=Tab.noType;
				}
			}else {
				cond.struct=boolType;
			}
		}
	}
	
	@Override
	public void visit(CondFact_expr cond) {
		Struct type = cond.getExpr().struct;
		if(!type.equals(boolType)) {
			report_error("Tip uslovnog izraza nije bool", cond);
			cond.struct=Tab.noType;
		}else {
			cond.struct=boolType;
		}
	}
	
	
	//Condition za AND
	@Override
	public void visit(CondFactList_condfact condfact) {
		condfact.struct=condfact.getCondFact().struct;
	}
	
	@Override
	public void visit(CondFactList_logand condfact) {
		Struct list = condfact.getCondFactList().struct;
		Struct fact= condfact.getCondFact().struct;
		if(list.equals(boolType) && fact.equals(boolType)) {
			condfact.struct=boolType;
		}else {
			report_error("AND vrednosti koje nisu bool", condfact);
			condfact.struct=Tab.noType;
		}
	}
	
	@Override
	public void visit(CondTerm condterm) {
		condterm.struct=condterm.getCondFactList().struct;
	}
	
	//Condition za OR
	
	@Override
	public void visit(CondTermList_condterm condterm) {
		condterm.struct=condterm.getCondTerm().struct;
	}
	
	@Override
	public void visit(CondTermList_logor condterm) {
		Struct list = condterm.getCondTermList().struct;
		Struct term= condterm.getCondTerm().struct;
		if(list.equals(boolType) && term.equals(boolType)) {
			condterm.struct=boolType;
		}else {
			report_error("OR vrednosti koje nisu bool", condterm);
			condterm.struct=Tab.noType;
		}
	}
	
	@Override
	public void visit(Condition condition) {
		condition.struct=condition.getCondTermList().struct;
		if(!condition.struct.equals(boolType)) {
			report_error("Uslov nije bool tipa", condition);
		}
	}
	
	
	
	@Override
	public void visit(Type type) {
		Obj typeObj = Tab.find(type.getI1());
		if(typeObj == Tab.noObj) {
			report_error("Nepostojeci tip podatka: " + type.getI1(), type);
			type.struct = currentType = Tab.noType;
		}else if(typeObj.getKind() != Obj.Type) {
			report_error("Tip podatka ne postoji: " + type.getI1(), type);
			type.struct = currentType = Tab.noType;
		}else {
			type.struct = currentType=typeObj.getType();
		}
		
	}
	
}