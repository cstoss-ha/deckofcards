package com.deckofcards;

import java.util.Collection;
import java.util.List;

import com.deckofcards.Deck.DeckIterator;
import com.deckofcards.exception.IllegalActionException;
import com.deckofcards.exception.NoSuchCardException;

public class Game {
	private Deck deck;
	private int numPlayers;
	private Hand[] hands;

	public Game(Deck deck){
		this.deck = deck;
	}
	
	public Hand[] dealAll(int players){
		return dealAll(players, -1);
	}
	public Hand[] dealAll(int players, int dealer){
		if(players <1)
			throw new IllegalActionException("Requires at least 1 player.");
		if(dealer <-1)
			throw new IllegalActionException("Dealer must be between 0 and " + (players-1));
		int firsthand = (dealer+1) % players;	
		Hand[] hands = new Hand[players];
	
		for(int i=0;i< players;i++){
			hands[i] = new Hand();
		}
		int currentPlayer = 0;
		DeckIterator di = deck.iterator();
		while(di.hasNext()){
			hands[(firsthand+currentPlayer) % players].add(di.next());
			currentPlayer++;
		}			
		return hands;
	}
	
	public Hand[] deal(int players, int cards){
		return deal(players, cards, -1);
	}
	
	public Hand[] deal(int players, int cards, int dealer){
		if(players <1)
			throw new IllegalActionException("Players cannot be less than 1.");
		if(cards <1)
			throw new IllegalActionException("Cards cannot be less than 1.");
		if(dealer <-1)
			throw new IllegalActionException("Dealer must be between 0 and " + (players-1));
		int firsthand = (dealer+1) % players;	
		Hand[] hands = new Hand[players];
	
		for(int i=0;i< players;i++){
			hands[i] = new Hand();
		}	
		DeckIterator di = deck.iterator();
		if((cards*players) <= (deck.size()- deck.getIndex())){
			for(int i=0;i<cards;i++){
				for(int j=0;j<players;j++){
					hands[(j+firsthand) % players].add(di.next());
				}
			}
		}
		else{
			throw new IllegalActionException("The deal requested requires " + (cards*players) + " cards. There are only " + (deck.size()- deck.getIndex()) + " cards left in the Deck.");			
		}			
		return hands;
	}

	

	public class Hand extends AbstractHand{
		/**
		 * 
		 */
		private static final long serialVersionUID = 4579050684757705371L;
		/**
		 * An empty Hand Constructor.
		 */
		public Hand(){
			super();
		}

		/**
		 * Constructs a Hand made up of the Cards in the List Object. 
		 * It will verify that this hand can legally be made up from the Deck <tt>verifyDeck</tt>.
		 * 
		 * @param hand the List of Cards to include in the Hand.
		 * @param verifyDeck the Deck to verify against
		 */
		private Hand(List<Card> hand){
			this(hand.toArray(new Card[hand.size()]));
		}
		
		/**
		 * Constructs a Hand made up of the Cards in the List Object. 
		 * It will verify that this hand can legally be made up from the Deck <tt>verifyDeck</tt>.
		 * 
		 * @param cards the Array of Cards to include in the Hand.
		 * @param verifyDeck the Deck to verify against
		 */
		private Hand(Card...cards){
			super();
			for(Card c : cards){
				if(c != null)
					this.add(c);			
			}
		}
				
		@Override
		public boolean add(Card c){		
			System.out.println("Adding " + c + ", index: " + deck.getIndex());
			if(deck.isLastPulled(c) || deck.isRemaining(c)){				
				return super.add(c);
			}
			else{
				if(!deck.contains(c))
					throw new NoSuchCardException("Card " + c + " is not in the Deck.");
				else
					throw new IllegalActionException("Card " + c + " has already been used.");
			}
		}
		@Override
		public void add( int index, Card c){
			if(deck.isLastPulled(c))
				super.add(index, c);
			else{
				if(!deck.contains(c))
					throw new NoSuchCardException("Card " + c + " is not in the Deck.");
				else
					throw new IllegalActionException("Card " + c + " has already been used.");
			}
		}
		
		@Override
		public boolean addAll(Collection<? extends Card> cards){
			for(Card c : cards){
				if(!deck.isLastPulled(c)){
					if(!deck.contains(c))
						throw new NoSuchCardException("Card " + c + " is not in the Deck.");
					else
						throw new IllegalActionException("Card " + c + " has already been used.");					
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
			iae.setHand(this);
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
					iae.setHand(this);
					throw iae;		
				}
			}
			return cards;
		}
	}
}
