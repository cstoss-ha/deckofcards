package com.deckofcards;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.deckofcards.Card.CardSuit;
import com.deckofcards.Card.CardValue;
import com.deckofcards.exception.IllegalActionException;


public class OldHand extends AbstractHand{
	/**
	 * 
	 */
	private static final long serialVersionUID = 4579050684757705371L;
	private Deck verifyDeck;
	/**
	 * An empty Hand Constructor.
	 */
	public OldHand(Deck verifyDeck){
		super();
		this.verifyDeck= verifyDeck;
	}
	/**
	 * The preferred Constructor.
	 * This takes in a <tt>Deck</tt> and a list of indexes referring to
	 * positions of <tt>Cards</tt> within the <tt>Deck</tt>. This ensures all cards come from
	 * a valid <tt>Deck</tt> Object.
	 * @param verifyDeck the Deck to pull cards from
	 * @param indexes the indexes of the Cards to pull from the Deck
	 */
	public OldHand(Deck verifyDeck, int ... indexes){
		super();
		this.verifyDeck= verifyDeck;
		for(int i : indexes){
			if(i < verifyDeck.size())
				super.add(verifyDeck.get(i));				
		}
	}
	
	/**
	 * Constructs a Hand made up of the Cards in the List Object. 
	 * It will verify that this hand can legally be made up from the Deck <tt>verifyDeck</tt>.
	 * 
	 * @param hand the List of Cards to include in the Hand.
	 * @param verifyDeck the Deck to verify against
	 */
	public OldHand(Deck verifyDeck, List<Card> hand){
		this(verifyDeck, hand.toArray(new Card[hand.size()]));
	}
	
	/**
	 * Constructs a Hand made up of the Cards in the List Object. 
	 * It will verify that this hand can legally be made up from the Deck <tt>verifyDeck</tt>.
	 * 
	 * @param cards the Array of Cards to include in the Hand.
	 * @param verifyDeck the Deck to verify against
	 */
	public OldHand(Deck verifyDeck, Card...cards){
		super();
		this.verifyDeck= verifyDeck;
		for(Card c : cards){
			if(c != null)
				this.add(c);			
		}
	}
	

	@Override
	public void add( int index, Card c){
		if(!verifyDeck.remove(c)){
			IllegalActionException iae = new IllegalActionException("Cannot include Card " + c + ". It is not a valid Card in this Deck.");
			iae.setCard(c);
			iae.setDeck(verifyDeck);
			//iae.setHand(this);
			throw iae;
		}
		super.add(index, c);
	}
	
	@Override
	public boolean addAll(Collection<? extends Card> cards){
		for(Card c : cards){
			if(c != null){
				super.add(c);
				if(!verifyDeck.remove(c)){
					IllegalActionException iae = new IllegalActionException("Cannot include Card " + c + ". It is not a valid Card in this Deck.");
					iae.setCard(c);
					iae.setDeck(verifyDeck);
			//		iae.setHand(this);
					throw iae;
				}
			}			
		}
		return super.addAll(cards);
	}
	

	public Card playCard(Card card){
		if(super.remove(card)){		
			return card;
		}
		IllegalActionException iae = new IllegalActionException("Cannot play Card " + card + ". It is not a valid Card in this Hand: "+ this);
		iae.setCard(card);
		//iae.setHand(this);
		throw iae;		
	}
	
	/**
	 * Removes a Set of Cards from a hand.
	 * The entire Set must be present in the Hand for this method to work. What this means
	 * is that this will remove Card if and only if all Cards in <tt>cards</tt> are present in
	 * the hand. If one or more Cards in <tt>cards</tt> is not present (taking into account that a 
	 * Hand may consist of duplicate cards) no cards are removed.
	 * <p>
	 * <b>For Example</b>:<br>
	 * In the Hand: [6C, 8D, KD, KC, 7S, 6C]<br>
	 * This Collection of Cards can be removed: [6C, 6C, 8D]<br>
	 * As can this Collection: [KD, KC]<br>
	 * However this one cannot: [6C, AS, 8D] since the [AS] is not present in the Hand<br>
	 *
	 * @param cards the Cards to remove.
	 * @return
	 */
	public Collection<Card> playCards(Collection<Card> cards){
		Card[] cardArray = cards.toArray(new Card[cards.size()]);
		for(int i=0;i< cardArray.length;i++){
			// If the .remove() method returns false, this means that
			// the Card was not present in the Hand. Therefore re-add all Cards.
			if(!super.remove(cardArray[i])){
				for(int j=i-1;j>-1;j--){
					super.add(cardArray[j]);
				}
				IllegalActionException iae = new IllegalActionException("Cannot play Cards " + cards + ". One or more Cards are not valid in this Hand: "+ this);
				iae.setCard(cardArray[i]);
				//iae.setHand(this);
				throw iae;		
			}
		}
		return cards;
	}
}
