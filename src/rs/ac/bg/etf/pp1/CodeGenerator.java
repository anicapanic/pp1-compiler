package rs.ac.bg.etf.pp1;

import java.util.*;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor{
	private int mainPc;
	
	private Struct setType= Tab.find("set").getType();
	
	public int getmainPc() {
		return this.mainPc;
	}
	
	private void methCode() {
		//Metode ord i chr
		Obj ordMeth = Tab.find("ord");
		Obj chrMeth = Tab.find("chr");
		ordMeth.setAdr(Code.pc);
		chrMeth.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(1);
		Code.put(1);
		Code.put(Code.load_n);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		//Metoda len
		Obj lenMeth = Tab.find("len");
		lenMeth.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(1);
		Code.put(1);
		Code.put(Code.load_n);
		Code.put(Code.arraylength);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		//METODA ADD(SET, ELEM)
		Obj addMeth = Tab.find("add");
		addMeth.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		Code.put(Code.load_n);
		Code.put(Code.load_1);//na steku ...,set,val
		/*************PETLJA I PROVERE*********************************/
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x1);
		Code.put(Code.dup_x2);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.put(Code.dup_x1);
		Code.loadConst(1);
		Code.putFalseJump(Code.ge, 0); //if set[0]>=i(1) then else jump
		int addPrep1Fixup = Code.pc-2;
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x2);
		Code.loadConst(1);
		Code.put(Code.dup_x2);
		Code.put(Code.aload);
		Code.putFalseJump(Code.eq,0);
		int loopFixup=Code.pc-2;
		Code.put(Code.pop);
		int endPart = Code.pc;
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		//LOOP
		int loopStart = Code.pc;
		Code.fixup(loopFixup);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.dup_x1);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.putFalseJump(Code.le,0);
		int addPrep2Fixup = (Code.pc-2);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.aload);
		Code.putFalseJump(Code.ne,endPart);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.putJump(loopStart);
		
		Code.fixup(addPrep1Fixup);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.putJump(0);
		int add1Fixup = Code.pc-2;
		
		Code.fixup(addPrep2Fixup);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.putJump(0);
		int add2Fixup = Code.pc-2;
		
		Code.fixup(add1Fixup);
		Code.fixup(add2Fixup);
		/*******************KRAJ PETLJE I PROVERA*********************/
		
		//na steku ...set, val
		//ovde ide logika za add
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.loadConst(0);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup);
		Code.loadConst(0);
		Code.put(Code.aload);
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.astore);
		Code.put(Code.astore);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		//METODA ADDALL(SET, NIZ)
		Obj addAllMeth = Tab.find("addAll");
		addAllMeth.setAdr(Code.pc);
		Code.put(Code.enter);
		Code.put(2);
		Code.put(2);
		Code.put(Code.load_n);
		Code.put(Code.load_1);//na steku ...,set,niz
		Code.put(Code.dup_x1);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup);
		Code.put(Code.arraylength);
		Code.loadConst(0);
		Code.put(Code.dup_x2);
		int jumpAdr = Code.pc;
		Code.putFalseJump(Code.gt, 0);
		int endFixupAddAll = Code.pc-2;
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.aload);
		//poziv metode Add
		int offs = addMeth.getAdr() - Code.pc;
		Code.put(Code.call);
		Code.put2(offs);
		//izlazak iz metode Add
		Code.loadConst(1);
		Code.put(Code.add);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.dup_x2);
		Code.put(Code.pop);
		Code.put(Code.dup_x2);
		Code.put(Code.dup2);
		Code.put(Code.arraylength);
		Code.put(Code.dup_x1);
		Code.put(Code.pop);
		Code.putJump(jumpAdr);
		//End
		Code.fixup(endFixupAddAll);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.pop);
		Code.put(Code.exit);
		Code.put(Code.return_);
		
		
		
		
	}
	
	CodeGenerator(){
		this.methCode();
	}
	
	
	//METHOD
	
		@Override
		public void visit(MethTypeAndName_void meth) {
			meth.obj.setAdr(Code.pc);
			if(meth.getI1().equalsIgnoreCase("main")) {
				this.mainPc=Code.pc;
			}
			Code.put(Code.enter);
			Code.put(meth.obj.getLevel()); //b1
			Code.put(meth.obj.getLocalSymbols().size()); //b2
			
		}
		
		@Override
		public void visit(MethTypeAndName_type meth) {
			meth.obj.setAdr(Code.pc);
			Code.put(Code.enter);
			Code.put(meth.obj.getLevel()); //b1
			Code.put(meth.obj.getLocalSymbols().size()); //b2
			
		}
		
		@Override
		public void visit(MethodDecl methDecl) {
			Code.put(Code.exit);
			Code.put(Code.return_);
		}
		
		
		//STATEMENT
		
		//Designator Statement
		@Override
		public void visit(DesignatorStatement_a desAssign) {
			Code.store(desAssign.getDesignator().obj);
		}
		
		
		@Override
		public void visit(DesignatorStatement_meth desMeth) {
			int offs = desMeth.getDesignator().obj.getAdr()-Code.pc;
			Code.put(Code.call);
			Code.put2(offs);
			if(desMeth.getDesignator().obj.getType() != Tab.noType) {
				Code.put(Code.pop);
			}
		}
		
		
		@Override
		public void visit(DesignatorStatement_inc desInc) {
			if(desInc.getDesignator().obj.getKind() == Obj.Elem) {
				Code.put(Code.dup2);
			}
			Code.load(desInc.getDesignator().obj);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.store(desInc.getDesignator().obj);
		}
		
		@Override
		public void visit(DesignatorStatement_dec desDec) {
			if(desDec.getDesignator().obj.getKind() == Obj.Elem) {
				Code.put(Code.dup2);
			}
			Code.load(desDec.getDesignator().obj);
			Code.loadConst(1);
			Code.put(Code.sub);
			Code.store(desDec.getDesignator().obj);
		}
		
		@Override
		public void visit(DesignatorStatement_set desStmt_set) {
			Code.load(desStmt_set.getDesignator().obj);
			//na steku stoji ...s2,s3,s1 ako je bilo s1=s2 union s3;
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.loadConst(0);
			int out1 = Code.pc;
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.dup);
			Code.loadConst(1);
			Code.loadConst(1);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.add);
			Code.putFalseJump(Code.ne, 0);
			int jump1fixup = Code.pc-2;
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup);
			Code.loadConst(0);
			Code.put(Code.aload);
			Code.loadConst(1);
			Code.put(Code.dup_x2);
			int jumpAddr = Code.pc;
			Code.putFalseJump(Code.ge, 0);
			int jump2fixup = Code.pc-2;
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.aload);
			//poziv funkcije add
			int offs = Tab.find("add").getAdr()-Code.pc;
			Code.put(Code.call);
			Code.put2(offs);
			//gotov poziv funkcije add
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup2);
			Code.loadConst(0);
			Code.put(Code.aload);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.putJump(jumpAddr);
			
			Code.fixup(jump2fixup);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.putJump(out1);
			
			Code.fixup(jump1fixup);
			Code.put(Code.pop);
			
		}
		
		@Override
		public void visit(SetOperation setOp) {
			Code.load(setOp.getDesignator().obj);
			Code.load(setOp.getDesignator1().obj);
		}
		
		
		
		//Statement
		@Override
		public void visit(Statement_print stmtPrint) {
			if(stmtPrint.getExpr().struct.equals(setType)) {
				Code.put(Code.dup);
				Code.loadConst(0);
				Code.put(Code.aload);
				Code.put(Code.dup_x1);
				Code.loadConst(1);
				Code.put(Code.dup_x1);
				int jumpAdr = Code.pc;
				Code.putFalseJump(Code.ge, 0);
				int endJump = Code.pc-2;
				Code.put(Code.dup_x2);
				Code.put(Code.dup_x1);
				Code.put(Code.pop);
				Code.put(Code.dup_x1);
				Code.put(Code.dup_x2);
				Code.put(Code.pop);
				Code.put(Code.aload);
				//stampanje dohvacenog elementa
				Code.loadConst(0);
				Code.put(Code.print);
				Code.loadConst(32);
				Code.loadConst(0);
				Code.put(Code.bprint);
				//gotovo stampanje
				Code.put(Code.dup_x2);
				Code.put(Code.pop);
				Code.put(Code.dup_x2);
				Code.put(Code.dup_x1);
				Code.put(Code.pop);
				Code.loadConst(1);
				Code.put(Code.add);
				Code.put(Code.dup_x1);
				Code.putJump(jumpAdr);
				//End
				Code.fixup(endJump);
				Code.put(Code.pop);
				Code.put(Code.pop);
				Code.put(Code.pop);
				
				
			}else {
				Code.loadConst(0);
				if(stmtPrint.getExpr().struct.equals(Tab.charType)) {
					Code.put(Code.bprint);
				}else {
					Code.put(Code.print);
				}
			}
			
			
		}
		
		
		@Override
		public void visit(Statement_printnum stmtPrintNum) {
			Code.loadConst(stmtPrintNum.getN2());
			if(stmtPrintNum.getExpr().struct.equals(Tab.charType)) {
				Code.put(Code.bprint);
			}else {
				Code.put(Code.print);
			}
			
		}
		

		@Override
		public void visit(Statement_ret stmtRet) {
			Code.put(Code.exit);
			Code.put(Code.return_);
		}
		
		@Override
		public void visit(Statement_retexpr stmtRetExpr) {
			Code.put(Code.exit);
			Code.put(Code.return_);
		}
		
		@Override
		public void visit(Statement_read stmtRead) {
			if(stmtRead.getDesignator().obj.getType().equals(Tab.charType)) {
				Code.put(Code.bread);
			}else {
				Code.put(Code.read);
			}
			Code.store(stmtRead.getDesignator().obj);
		}
		
	
		//EXPR
		
		@Override
		public void visit(AddopTermList_addop addList) {
			if(addList.getAddop() instanceof Addop_plus) {
				Code.put(Code.add);
			}else if(addList.getAddop() instanceof Addop_minus) {
				Code.put(Code.sub);
			}
		}
		
		
		@Override
		public void visit(MulopFactorList_m mullList) {
			if(mullList.getMulop() instanceof Mulop_mul) {
				Code.put(Code.mul);
			}else if(mullList.getMulop() instanceof Mulop_div) {
				Code.put(Code.div);
			}else if(mullList.getMulop() instanceof Mulop_rem) {
				Code.put(Code.rem);
			}
		}
		
		@Override
		public void visit(FactorBase_minus factMinus) {
			Code.put(Code.neg);
		}
		
		//FACTOR
		
		@Override
		public void visit(FactorBase_num factNum) {
			Code.loadConst(factNum.getN1()); //stavlja na stek konstantu
		}
		
		@Override
		public void visit(FactorBase_char factChar) {
			Code.loadConst(factChar.getC1()); //stavlja na stek konstantu
		}
		
		@Override
		public void visit(FactorBase_bool factBool) {
			Code.loadConst(factBool.getB1()); //stavlja na stek konstantu
		}
		
		
		@Override
		public void visit(FactorBase_new factNew) {
			if(factNew.getType().struct.equals(setType)) {
				Code.loadConst(1);
				Code.put(Code.add);
			}
			Code.put(Code.newarray);
			if(factNew.getType().struct.equals(Tab.charType)) {
				Code.put(0);
			}else {
				Code.put(1);
			}
		}
		
		
		@Override
		public void visit(FactorBase_meth factMeth) {
			int offs = factMeth.getDesignator().obj.getAdr()-Code.pc;
			Code.put(Code.call);
			Code.put2(offs);
			
			if(factMeth.getDesignator().obj.getName().equals("len")) {
				ActParList argList = factMeth.getActParList();
				Struct argStruct;
				if (argList instanceof ActParList_expr) {
					argStruct = ((ActParList_expr) argList).getActPar().getExpr().struct;
				}else {
					argStruct = Tab.noType;
				}
				if(argStruct.equals(setType)) {
					//na steku je ostala duzina niza
					Code.loadConst(1);
					Code.put(Code.sub); //oduzimam 1 da dobijem stvarnu duzinu seta
				}
			}
			
		}
		
		@Override
		public void visit(Expr_map exprMap) {
			Code.load(exprMap.getDesignator1().obj);//stavili smo adresu niza na stek
			Code.put(Code.dup);
			Code.put(Code.dup);
			Code.put(Code.arraylength);
			Code.put(Code.dup_x1);
			Code.loadConst(0);
			Code.put(Code.dup_x1);
			Code.putFalseJump(Code.gt, 0);
			int badEnding = Code.pc-2;
			Code.put(Code.dup_x1);
			Code.put(Code.aload);
			//poziv funkcije koja ocekuje element argument na steku
			int offs = exprMap.getDesignator().obj.getAdr()-Code.pc;
			Code.put(Code.call);
			Code.put2(offs);
			//zavrsetak poziva funkcije
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.dup_x2);
			int jumpAddr = Code.pc;
			Code.putFalseJump(Code.gt, 0);
			int goodEnding = Code.pc-2;
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.aload);
			//poziv funkcije koja ocekuje element argument na steku
			offs = exprMap.getDesignator().obj.getAdr()-Code.pc;
			Code.put(Code.call);
			Code.put2(offs);
			//zavrsetak poziva funkcije
			Code.put(Code.add);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.loadConst(1);
			Code.put(Code.add);
			Code.put(Code.dup_x2);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.put(Code.arraylength);
			Code.put(Code.dup_x1);
			Code.put(Code.pop);
			Code.putJump(jumpAddr);
			
			//bacice gresku
			Code.fixup(badEnding);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop);
			
			Code.fixup(goodEnding);
			Code.put(Code.dup_x2);
			Code.put(Code.pop);
			Code.put(Code.pop);
			Code.put(Code.pop); 
			
		}
		
		
		@Override
		public void visit(FactorBase_des factDes) {
			Code.load(factDes.getDesignator().obj); 
		}
		
		
		//Designator
		@Override
		public void visit(DesignatorArrayName desArrName) {
			Code.load(desArrName.obj); 
		}
		
		@Override
		public void visit(Designator_elem desElem) {
			Obj arrObj = desElem.getDesignatorArrayName().obj;
			//provera da nije los in indeks
			Code.put(Code.dup2);
			Code.put(Code.aload);
			Code.put(Code.pop);
			//spec obrada za set
			if(arrObj !=  Tab.noObj && arrObj.getType().equals(setType)) {
				Code.loadConst(1);
				Code.put(Code.add);
			}
		}
		
		
		//CONDITION
		//jer ce se potencijalno skociti, u zavosnosti od tacnosti CondFact-a
		private Stack<Integer> potentialJumpCondFact = new Stack<>();
		private Stack<Integer> potentialJumpOutOfCondition = new Stack<>();
		private Stack<Integer> jumpOverThen = new Stack<>();
		private Stack<Integer> jumpOverElse = new Stack<>();
		
		private int returnRelop(Relop r) {
			if(r instanceof Relop_equalto) {
				return Code.eq;
			}else if(r instanceof Relop_notequalto) {
				return Code.ne;
			}else if(r instanceof Relop_greater) {
				return Code.gt;
			}else if(r instanceof Relop_greaterorequal) {
				return Code.ge;
			}else if(r instanceof Relop_less) {
				return Code.lt;
			}else if(r instanceof Relop_lessorequal) {
				return Code.le;
			}
			return 0;
				
		}
		
		@Override
		public void visit(CondFact_expr expr) {
			Code.loadConst(0);//posto nemamo s cim da uporedjujemo expr, guramo na stek nulu
			//iskacemo ukoliko je expr netacan tj. jednak 0
			Code.putFalseJump(Code.ne, 0); //citaj putELSEjump ako je !Code.ne tj. Code.eq (0==expr)
			potentialJumpCondFact.push(Code.pc-2); //dodaj adresu ove nule gde kasnije treba da se upise prava adresa skoka
			//ovde nastavlja onaj tacan CondFact koji nije iskocio, fixupovana adresa nije bila iskoriscena jer nije doslo do skoka
		}
		
		@Override
		public void visit(CondFact_exprelop exprRelop) {
			int relop = returnRelop(exprRelop.getRelop());
			Code.putFalseJump(relop, 0); //znaci uvek se cita da se skace na else granu ako je ispunjeno suprotno od uslova u zagradi, suprotno od relop-a
			potentialJumpCondFact.push(Code.pc-2);
		}
		
		
		@Override
		public void visit(CondTerm condTerm) {
			//za tacne
			Code.putJump(0); 							//skacemo na then deo if uslova jer smo tacni
			potentialJumpOutOfCondition.push(Code.pc-2);//cuvamo nasu adresu da bi mogli posle da je fixupujemo na then granu
			while(!potentialJumpCondFact.empty()) {		//fixupujemo sve adrese na koje se potencijalno skace putFalseJumpom:
				Code.fixup(potentialJumpCondFact.pop());
			}
		}
		
		@Override
		public void visit(Condition cond) {
			Code.putJump(0); //netacni idu na else granu
			jumpOverThen.push(Code.pc-2);
			//THEN
			while(!potentialJumpOutOfCondition.empty()) {
				Code.fixup(potentialJumpOutOfCondition.pop());
			}
		}
		
		@Override
		public void visit(ElseStatement_e nonElseStmt) {
			Code.fixup(jumpOverThen.pop());
		}
		
		@Override
		public void visit(ElseNonterminal elseNonterminal) {
			Code.putJump(0); //tacne preskacu else
			jumpOverElse.push(Code.pc-2); //adresa za sve tacne koje treba da preskoce else
			Code.fixup(jumpOverThen.pop());
		}
		
		@Override
		public void visit(ElseStatement_s elseStmt) {
			Code.fixup(jumpOverElse.pop());//vracamo tacne koji su preskocili else
			
		}
		
		//DO WHILE
		private Stack<Integer> doBegin = new Stack<>();
		
		@Override
		public void visit(DoNonterminal doNonterminal) {
			doBegin.push(Code.pc);
			breakJumps.push(new ArrayList<Integer>());
			continueJumps.push(new ArrayList<Integer>());
		}
		
		@Override
		public void visit(Statement_dowhilecon doWhile) {
			Code.putJump(doBegin.pop()); //tacne skacu na pocetak do
			Code.fixup(jumpOverThen.pop()); //netacne skacu posle do while statementa
			while(!breakJumps.peek().isEmpty()) {
				Code.fixup(breakJumps.peek().remove(0));
			}
			breakJumps.pop();
		}
		
		@Override
		public void visit(Statement_dowhilecondes stmt) {
			Code.putJump(doBegin.pop()); //tacne skacu na pocetak do
			Code.fixup(jumpOverThen.pop()); //netacne skacu posle do while statementa
			while(!breakJumps.peek().isEmpty()) {
				Code.fixup(breakJumps.peek().remove(0));
			}
			breakJumps.pop();
		}
		
		@Override
		public void visit(Statement_dowhile doWhileStmt) {
			Code.putJump(doBegin.pop()); //tacne skacu na pocetak do
			while(!breakJumps.peek().isEmpty()) {
				Code.fixup(breakJumps.peek().remove(0));
			}
			breakJumps.pop();
		}
		
		//BREAK, CONTINUE
		private Stack<List<Integer>> breakJumps = new Stack<>();
		private Stack<List<Integer>> continueJumps = new Stack<>();
		
		@Override
		public void visit(Statement_break stmtBreak) {
			Code.putJump(0);
			breakJumps.peek().add(Code.pc-2);
		}
		
		@Override
		public void visit(Statement_continue stmtContinue) {
			Code.putJump(0);
			continueJumps.peek().add(Code.pc-2);
		}
		
		@Override
		public void visit(WhileNonterminal whileNonterminal) {
			while(!continueJumps.peek().isEmpty()) {
				Code.fixup(continueJumps.peek().remove(0));
			}
			continueJumps.pop();
		}
	
	
}
