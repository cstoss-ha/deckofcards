package com.deckofcards.exception;

import java.util.NoSuchElementException;

import com.deckofcards.Card;
import com.deckofcards.Deck;
import com.deckofcards.Game.Hand;

public class IllegalActionException extends NoSuchElementException {
	private static final long serialVersionUID = -2275755459593584291L;
	private Card c;
	private Deck d;
	private Hand h;
	private boolean involvesDeck;
	private boolean involvesCard;
	private boolean involvesHand;
	
	public IllegalActionException(String s){
		super(s);		
	}

	public void setCard(Card c) {
		this.c = c;
		this.involvesCard = true;
	}

	public void setDeck(Deck d) {
		this.d = d;
		this.involvesDeck = true;
	}

	public void setHand(Hand h) {
		this.h = h;
		this.involvesHand = true;
	}

	public Card getCard() {
		return c;
	}

	public Deck getDeck() {
		return d;
	}

	public Hand getHand() {
		return h;
	}

	public boolean involvesDeck() {
		return involvesDeck;
	}

	public boolean involvesCard() {
		return involvesCard;
	}
	public boolean involvesHand() {
		return involvesHand;
	}
}
