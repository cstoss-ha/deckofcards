package com.deckofcards.exception;

import java.util.NoSuchElementException;

public class NoSuchCardException extends NoSuchElementException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5804502834968130114L;

	public NoSuchCardException(){
		super();
	}
	public NoSuchCardException(String s){
		super(s);
	}
	public NoSuchCardException(Throwable t){
		super();
		initCause(t);
	}
}
