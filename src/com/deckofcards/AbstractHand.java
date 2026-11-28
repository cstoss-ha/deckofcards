package com.deckofcards;

import java.util.ArrayList;

import com.deckofcards.Card.CardSuit;
import com.deckofcards.Card.CardValue;
import com.deckofcards.exception.IllegalActionException;

public abstract class AbstractHand extends ArrayList<Card> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1739489901898365267L;
	
	/**
	 * Determines if the hand has a Joker.
	 * @return true if and only if the hand has at least one Joker.
	 */
	public boolean hasJoker(){
		return hasA(CardValue.JOKER);
	}
	/**
	 * Determines if the Hand has a card with the value specified.
	 * 
	 * @param cardValue the value to search the Hand for
	 * @return true if a card with the Value Indicated exists, false otherwise.
	 */
	public boolean hasA(CardValue cardValue){
		for(Card c : this){
			if(c.getCardValue().equals(cardValue))
				return true;
		}
		return false;
	}
	/**
	 * Determines if the Hand has a card with the Suit specified.
	 * 
	 * @param cardSuit the Suit to search the Hand for
	 * @return true if a card with the Suit Indicated exists, false otherwise.
	 */
	public boolean hasA(CardSuit cardSuit){
		for(Card c : this){
			if(c.getCardSuit().equals(cardSuit))
				return true;
		}
		return false;
	}
}
