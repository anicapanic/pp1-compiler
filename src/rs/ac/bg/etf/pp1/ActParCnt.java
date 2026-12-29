package rs.ac.bg.etf.pp1;

import rs.ac.bg.etf.pp1.ast.*;
import java.util.*;
import rs.etf.pp1.symboltable.concepts.*;

public class ActParCnt extends VisitorAdaptor {
	List<Struct> actParList;
	Stack<List<Struct>> actParLists = new Stack<>();
	
	@Override
	public void visit(ActParNone aList) {
		actParLists.push(new ArrayList<>());
	}
	
	@Override
	public void visit(ActPar a) {
		actParLists.peek().add(a.getExpr().struct);
	}
	
	@Override
	public void visit(ActParList_expr list) {
		actParList = actParLists.pop();
	}
	
	@Override
	public void visit(ActParList_e elist) {
		actParList = actParLists.pop();
	}
}
