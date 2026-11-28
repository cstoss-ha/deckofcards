package com.deckofcards.exception;

public class DeckIndexOutOfBoundsException extends
		ArrayIndexOutOfBoundsException {
	private int requestedIndex;
	private int maxIndex;

	/**
	 * 
	 */
	private static final long serialVersionUID = 8199286803061387264L;

	public DeckIndexOutOfBoundsException(int index){
		super("Deck index out of range: " + index);		
	}
	public DeckIndexOutOfBoundsException(int index,int size){
		super("Index: " + index + ", Size: " + size);		
		this.requestedIndex = index;
		this.maxIndex = size;
	}
	public int getRequestedIndex() {
		return requestedIndex;
	}
	public int getMaxIndex() {
		return maxIndex;
	}	
}

