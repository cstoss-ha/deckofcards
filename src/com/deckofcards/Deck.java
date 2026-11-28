package com.deckofcards;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;

import com.deckofcards.Card.CardSuit;
import com.deckofcards.Card.CardValue;

import com.deckofcards.Game.Hand;
import com.deckofcards.exception.DeckIndexOutOfBoundsException;
import com.deckofcards.exception.IllegalActionException;
import com.deckofcards.exception.NoSuchCardException;

/**
 * The representation of a deck of cards.<P>
 * The paradigm of the <tt>Deck</tt> Object is that of exactly how decks can be used in a
 * real game. You create a <tt>Deck</tt> with the attributes you would define of a normal deck.
 * The only mutable attribute is the <tt>wildCards</tt> property. This is because Wild Cards can be 
 * altered based on the individual "round" of the game being played.
 * <br>
 * The order of the Deck's contents can be re-arranged using the {@link #shuffle()}, 
 * {@link #cut(int)} or {@link #doubleCut(int, int)} methods. They cannot be re-arranged in a specific order.
 * <br>
 * By Default the creation of a new Deck is in the "box" order 2->Ace, Spades, Hearts, Clubs, Diamonds.
 * <br>
 * 
 * @author cstoss
 *
 */
public class Deck implements List<Card>, Comparable<Deck>{
	private List<Card> deck = new ArrayList<Card>(); 
	private int numberOfSets;
	private boolean isAceLow;
	private int index;
	private int numberOfJokers;
	private List<CardValue> excludeCardValues = new ArrayList<CardValue>();
	private List<CardSuit> excludeCardSuits = new  ArrayList<CardSuit>();	
	private Map<Card,Integer> wildCards = new HashMap<Card,Integer>();
	private DeckIterator di;
	private CardRankValueComparator cardComparator;
	private List<Hand> hands;
	
	/**
	 * Creates a Standard 52 Card Deck. (Aces are considered high)
	 * 
	 * TWO through ACE in suits HEARTS,CLUBS,SPADES,DIAMONDS (order not meaningful). 
	 */
	public Deck(){
		this(1);
	}
	/**
	 * Creates 52 Cards of a standard Deck multiplied by the number of Sets to include in that Deck. (Aces are considered high)
	 *<br>For example: A BlackJack Shoe could contain 6 full Decks. 
	 *
	 *@param numberOfSets number of sets of Cards to include
	 */
	public Deck(int numberOfSets){
		this(numberOfSets, false);
	}
	/**
	 * Creates 52 Cards of a standard Deck multiplied by the number of Sets to include in that Deck, specifying the ranked value of the Aces.
	 *
	 *@param numberOfSets number of sets of Cards to include
	 * 
	 * @param isAceLow true if the Ace is the lowest ranked value, false otherwise
	 */
	public Deck(int numberOfSets, boolean isAceLow){
		this(numberOfSets, isAceLow, 0);
	}	
	/**
	 * Creates a standard Deck multiplied by the number of Sets to include in that Deck, specifying the ranked value of the Aces and the number of Jokers
	 * in the deck.
	 *<br>
	 *For example: A standard 54 card deck would be created <tt>new Deck(1,false,2);</tt>
	 *@param numberOfSets number of sets of Cards to include
	 * 
	 * @param isAceLow true if the Ace is the lowest ranked value, false otherwise
	 * @param numberOfJokers the number of Jokers to include in the deck
	 */
	public Deck(int numberOfSets, boolean isAceLow, int numberOfJokers){
		this(numberOfSets, isAceLow, numberOfJokers, null, null);
	}
	/**
	 * Creates a complex Deck. Allows for any number of 52 card sets removing any <tt>excludeCardValues</tt> and <tt>excludeCardSuits</tt> as well
	 * as any number of jokers and determining the rank of the Aces.
	 *<br>
	 *For example: to exclude all HEARTS:<tt>
	 *	CardSuit[] excludeSuits = new CardSuit[1];
	 *	excludeSuits[0] = CardSuit.HEARTS;
	 *	Deck d = new Deck(1,false,2,CardValues.getValues(),excludeSuits);
	 *</tt>
	 *
	 *For a Euchre Deck you want to Exclude all Values 2-8 and all Suits of those values:<tt>
	 *	CardSuit[] excludeValues = new CardSuit[7];
	 *	excludeValues[0] = CardValue.TWO;
	 *	excludeValues[1] = CardValue.THREE;
	 *	excludeValues[2] = CardValue.FOUR;
	 *	excludeValues[3] = CardValue.FIVE;
	 *	excludeValues[4] = CardValue.SIX;
	 *	excludeValues[5] = CardValue.SEVEN;
	 *	excludeValues[6] = CardValue.EIGHT;	 
	 *	Deck d = new Deck(1,false,2,excludeValues,CardSuits.getValues());
	 *</tt>
	 *
	 *
	 *@param numberOfSets number of sets of Cards to include
	 * @param isAceLow true if the Ace is the lowest ranked value, false otherwise
	 * @param numberOfJokers the number of Jokers to include in the deck
	 * @param excludeCardValues Card Values to Exclude from the Deck
	 * @param excludeCardSuits Card Suits to Exclude from the Deck
	 */	
	public Deck(int numberOfDecks, boolean isAceLow, int numberOfJokers, CardValue[] excludeCardValues, CardSuit[] excludeCardSuits ){		
		this.numberOfSets =  numberOfDecks > 0 ? numberOfDecks : 1;
		this.isAceLow = isAceLow;
		this.index = 0;
		this.numberOfJokers = numberOfJokers> 0 ?numberOfJokers : 0;
		this.excludeCardSuits = Arrays.asList(excludeCardSuits != null ? excludeCardSuits : new CardSuit[]{} );
		this.excludeCardValues = Arrays.asList(excludeCardValues != null ? excludeCardValues : new CardValue[]{});
		buildNewDeck();
		cardComparator = new CardRankValueComparator(this);
	}
		
	/**
	 * Add an array of wildCards that have an equal rank of 0 (highest rank).
	 * 
	 * @param wildCards the array of Cards that are wild
	 */
	public void addWildCards(Card...wildCards){
		addWildCards(0, wildCards);
	}
	/**
	 * Add an array of wildCards that have an equal rank of <tt>rank</tt>.
	 * 
	 * @param rank the rank of the wild Cards being added. 0 being highest.
	 * @param wildCards the array of Cards that are wild
	 */	
	public void addWildCards(int rank, Card...wildCards){
		for(Card c :  wildCards)
			this.wildCards.put(c,rank);
	}

	private void buildNewDeck(){
		for(int i=0;i<numberOfSets;i++){
			for(CardSuit cs : CardSuit.values()){
				for(Card.CardValue cv : Card.CardValue.values()){
					if(!excludeCardValues.contains(cv) || !excludeCardSuits.contains(cs)){
						if(cv.requiresSuit())
							deck.add(new Card(cv, cs, true));
					}
				}
			}
		}
		for(int i=0;i<numberOfJokers;i++){
			deck.add(new Card(CardValue.JOKER, true));
			addWildCards(0, new Card(CardValue.JOKER, true));
		}
	}
	
	public boolean burn(int number){
		if(index+number <= size()){
			index+=number;
			return true;
		}
		else{
			IllegalActionException iae = new IllegalActionException("Not enough Cards left in Deck. Cannot burn " + number);
			iae.setDeck(this);
			throw iae;
		}
	}

	public int cardsLeft(){
		return size()-index;
	}

	public void clearWildCards(){
		wildCards.clear();
	}
	/**
	 * Compares two cards in relation to the Deck they are in. Takes into account wildCards, 
	 * Wild Card hierarchy (if applicable) and whether ACE is High or Low.
	 * 
	 * <b>NOTE:</b>It is important to note that the "ranked value" of a card is not the same as saying the cards are equal. For example; assuming 
	 * no wildCards the 7H and the 7S have an equal ranked value, but 7H.equals(7S) would return false, as the cards are not equal in terms of their 
	 * face value. This is an important distinction.
	 * 
	 * 
	 * 
	 * @param cardOne
	 * @param cardTwo
	 * @throws NoSuchCardException When one <tt>cardOne</tt> or <tt>cardTwo</tt> do not exist in the deck
	 * @return -1 if cardOne is lower than cardTwo, 0 if they are equal, 1 if cardOne is higher than cardTwo (in ranked value). 
	 * @see Deck.CardRankValueComparator#compare(Card, Card)
	 */
	public int compareCards(Card cardOne, Card cardTwo){
		return getCardComparator().compare(cardOne, cardTwo);
	}
	public int compareCards(int cardOneIndex, int cardTwoIndex){
		return compareCards(get(cardOneIndex), get(cardTwoIndex));
	}
	@Override
	public boolean contains(Object arg0) {
		return deck.contains(arg0);
	}
	@Override
	public boolean containsAll(Collection<?> arg0) {
		return deck.contains(arg0);
	}	
	
	/**
	 * "Cuts" the Deck. This is to say that all Cards from below the <tt>cutLocation</tt>
	 * are placed above the Cards from above the cutLocation.
	 * <br>
	 * Cutting the Deck [AH, KD, KH, 4C, QS] at position 2 would result in: [KH, 4C, QS, AH, KD] 
	 * 
	 * @param cutLocation an integer above the currentIndex, but less then the size of the Deck. If the number is 0 or below no cut is performed.
	 * @return as a Convenience the Deck object itself is returned so you can chain calls together.
	 */
	public Deck cut(int cutLocation){
		List<Card> newDeck = new ArrayList<Card>();
		if(cutLocation > getIndex() && cutLocation < deck.size()){
			if(getIndex() != 0)
				newDeck.addAll(deck.subList(0,getIndex()));
			newDeck.addAll(deck.subList(cutLocation, size()));
			newDeck.addAll(deck.subList(getIndex(), cutLocation));
			deck = newDeck;
		}
		return this;
	}
	
	
	/**
	 * This method performs a double cut on the deck. The cut splits the deck into three parts. 
	 * <ol>
	 * <li>[0, currentIndex)</li>
	 * <li>[currentIndex, minimum(curLocationOne,CutLocationtwo))</li>
	 * <li>[minimum(curLocationOne,CutLocationtwo), maximum(curLocationOne,CutLocationtwo))</li>
	 * <li>[maximum(curLocationOne,CutLocationtwo), Deck.size())</li>
	 * </ol>
	 * <br>
	 * Then re-orders them 1,4,2,3.<br>
	 * If currentIndex == 0, then step 1 is ignored.
	 * <br>
	 * This is to prevent cutting cards already played into the usable Deck.
	 * 
	 * @param cutLocationOne a cut Location
	 * @param cutLocationTwo a cut location
	 * @return this Deck Object, now in its rearranged for. This is a convenience for calling other methods directly against the Object.
	 */
	public Deck doubleCut(int cutLocationOne, int cutLocationTwo){
		if(cutLocationOne == cutLocationTwo)
			return cut(cutLocationOne);
			
		List<Card> newDeck = new ArrayList<Card>();
		int max = Math.max(cutLocationOne, cutLocationTwo); 
		int min = Math.min(cutLocationOne, cutLocationTwo);
		
		if( max > deck.size()){
			IllegalActionException iae = new IllegalActionException("The maximum cut can be made at " + (size()-1) + ", not " + max);
			iae.setDeck(this);
			throw iae;
		}
		
		if(min > getIndex()){
			if(getIndex() != 0)
				newDeck.addAll(deck.subList(0, min));
			newDeck.addAll(deck.subList(max, size()));
			newDeck.addAll(deck.subList(getIndex(), min));
			newDeck.addAll(deck.subList(min, max));
			deck = newDeck;
		}
		else{
			IllegalActionException iae = new IllegalActionException("The minimum cut can be made at " + getIndex() + ", not " + min);
			iae.setDeck(this);
			throw iae;
		}
		return this;
	}
	@Override
	/**
	 * Returns the card at the index specified.
	 * @returns the Card at the index specified
	 * @param index the index in the Deck of the card to get
	 * @throws DeckIndexOutOfBoundsException if the index is greater than the size of the Deck.
	 */
	public Card get(int index) {
		try{
			return deck.get(index);
		}catch(IndexOutOfBoundsException ioobe){
			throw new DeckIndexOutOfBoundsException(index, size());
		}
		
	}
	/**
	 * Returns the current index in the Deck.
	 * 
	 * @return the index in the deck
	 */
	public int getIndex() {
		return index;
	}
	/**
	 * Returns the number of Sets inside the Deck
	 * 
	 * @return the number of Sets.
	 */
	public int getNumberOfSets() {
		return numberOfSets;
	}

	@Override
	/**
	 * returns the Index of the specified Card. As per 
	 * 
	 */
	public int indexOf(Object arg0) {
		if(arg0 == null)
			throw new NullPointerException("A Deck cannot contain null Objects");
		if(!(arg0 instanceof Card))
			throw new ClassCastException("An Object of " + arg0.getClass() + " cannot be found in a Deck");				
		return deck.indexOf(arg0);
	}
	/**
	 * @return the isAceLow
	 */
	public boolean isAceLow() {
		return isAceLow;
	}
	/**
	 * Does the specified Card remain in the deck.<br>
	 * That is to say 
	 * returns true, if and only if this is true: <tt>indexOf(card) >= getIndex()</tt>
	 * @param card the 
	 * @return
	 */
	public boolean isRemaining(Card card){
		return  indexOf(card) >= getIndex() ? true : false; 
	}

	protected boolean isLastPulled(Card card){
		return  indexOf(card) == (getIndex()-1) ? true : false; 
	}
	@Override
	public boolean isEmpty() {
		return deck.isEmpty();
	}

	/**
	 * Returns the Comparator that uses the Deck's definition to compare Cards.
	 * 
	 * Using this comparator when sorting will guarantee that the cards will be sorted as
	 * per the Deck's definition. Taking into account Ace's position, wild Cards and Jokers.
	 *  
	 *  <b>NOTE</b>: Cards of equal face value who do not appear in the list of wildCards give no inherent value to suit. Therefore
	 *  the order of suits when sorting based on this comparator in indeterminant. 
	 *   
	 *  @see #compareCards(Card, Card)
	 *  @see Deck.CardRankValueComparator#compare(Card, Card)
	 * @return the Comparator for this Deck's definition
	 */
	public CardRankValueComparator getCardComparator(){
		return cardComparator;
	}
	/**
	 * This is a convenience method implemented to allow a quick iteration through
	 * a deck using standard methods of the {@link java.util.Iterator} class.
	 */
	public DeckIterator iterator() {
		return di == null ? (di = new DeckIterator()) : di; 
	}

	@Override
	public int lastIndexOf(Object arg0) {
		return deck.lastIndexOf(arg0);
	}
	
	public boolean isWildCard(Card c){
		return wildCards.containsKey(c);
	}
	/**
	 * Returns the rank of a Wild Card or <tt>null</tt> if the card is not wild.
	 * @param c the card to check the rank it has
	 * @return the rank of the card requested or null if it is not wild.
	 */
	public Integer wildCardRank(Card c){
		return wildCards.get(c);
	}

	/**
	 * Removes a set of Cards from the wild card list.
	 * 
	 * If the card was not in the wild Cards Map to begin with then it will be ignored.
	 * @param wildCards the card(s) to remove
	 */
	public void removeWildCards(Card...wildCards){
		for(Card c :  wildCards)
			this.wildCards.remove(c);
	}
	
	/**
	 * Sets the index to the start of the deck.
	 */
	public void reset(){
		setIndex(0);
	}
	
	/**
	 * @param index the index to set
	 */
	public void setIndex(int index) {
		if(index >= 0 && index < size())
			this.index = index;
		else if(index < 0 || index >= size())
			throw new DeckIndexOutOfBoundsException(index, size());
	}
	
	/**
	 * Allows you to rank wild cards. The Entry of the map is that of a particular card (ie. 6H) and the
	 * rank it has in relation to the Deck.
	 * For example if you rank JS = 1 and JH = 2 then JS is now considered greater than the JH.
	 * 
	 * If they are ranked as JS = 1 and JH = 1, then are considered equivalent.
	 * 
	 * This is useful for example in a game where suit matters.<br>
	 * For example:<br>
	 * In Euchre:<br>JS=1,JC=2,AS=3,KS=4,QS=5,10S=6,9S=7
	 * <br>
	 * In Hearts:<br>
	 * AH=1,KH=2,QH=3,...,3H=12,2H=13
	 * 
	 * All cards not in this ranked list are then considered solely on their face value. See {@link #cardComparator}
	 * @param wildCards the rank of the cards considered "wild". In other words the cards that their face value is not the same
	 * as their actual value in a particular game.
	 * @see #cardComparator
	 */
	public void setWildCards(Map<Card,Integer> wildCards){
		this.wildCards = wildCards;
	}
	/**
	 * Shuffles the Deck. This reorganizes the remaining cards in the  Deck using {@link Collections#shuffle(List)}.
	 * @return as a Convenience the Deck object itself is returned so you can chain calls to .shuffle() together. ie. myDeck.shuffle().shuffle()
	 */
	public Deck shuffle(){
		if(getIndex() > 0){
			List<Card> newDeck = new ArrayList<Card>();
			newDeck.addAll(deck.subList(0, getIndex()));
			List<Card> shuffledPart = deck.subList(getIndex(), size());
			Collections.shuffle(shuffledPart);
			newDeck.addAll(shuffledPart);
			deck = newDeck;
		}
		else{
			Collections.shuffle(deck);
		}		
		return this;
	}
	
	public Map<Card,Integer> getWildCards(){
		return wildCards;
	}
	
	/**
	 * Gets the number of cards in the deck
	 * 
	 * @return the number of cards in the deck
	 * 
	 */
	public int size(){
		return deck.size();
	}
	
	/**
	 * Builds a <tt>Hand</tt> from a subList of Cards.
	 * 
	 * This is mutable set of Cards.
	 * 
	 * @param arg0 start of the subList (inclusive)
	 * @param arg1 end of the sublist (exclusive)
	 * @return the Hand representing this subList
	 * 
	 */
	public Hand subList(int arg0, int arg1) {		
		return null; //new Hand(deck.subList(arg0, arg1));
	}

	/**
	 * Turn the deck into an Array of Cards. 
	 * @return an Array of the Cards in this Deck.
	 */
	public Object[] toArray() {
		return deck.toArray();
	}
	
	@Override
	public <T> T[] toArray(T[] arg0) {
		return deck.toArray(arg0);
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be added to a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public boolean add(Card arg0) {
		throw new UnsupportedOperationException("Cannot add cards to a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be added to a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public void add(int arg0, Card arg1) {
		throw new UnsupportedOperationException("Cannot add cards to a Deck");		
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be removed from a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public void clear() {
		throw new UnsupportedOperationException("Cannot remove cards to a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * By Definition a <tt>ListIterator</tt> allows backwards and forwards traversal of
	 * a deck. This is not how a Deck is used.
	 * @see #iterator()
	 * @see #next()
	 * 
	 */
	@Override
	public ListIterator<Card> listIterator() {
		throw new UnsupportedOperationException("Traversing a Deck in this manner is not supported");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * By Definition a <tt>ListIterator</tt> allows backwards and forwards traversal of
	 * a deck. This is not how a Deck is used.
	 * @see #iterator()
	 * @see #next()
	 * 
	 */
	@Override
	public ListIterator<Card> listIterator(int arg0) {
		throw new UnsupportedOperationException("Traversing a Deck in this manner is not supported");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be removed from a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public boolean remove(Object arg0) {
		throw new UnsupportedOperationException("Cannot remove cards from a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be added to a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public boolean addAll(Collection<? extends Card> arg0) {
		throw new UnsupportedOperationException("Cannot add cards to a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be added to a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public boolean addAll(int arg0, Collection<? extends Card> arg1) {
		throw new UnsupportedOperationException("Cannot add cards to a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be removed from a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public boolean removeAll(Collection<?> arg0) {
		throw new UnsupportedOperationException("Cannot remove cards from a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be removed from a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public boolean retainAll(Collection<?> arg0) {
		throw new UnsupportedOperationException("Cannot remove cards from a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be arbitrarily set within a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public Card set(int arg0, Card arg1) {
		throw new UnsupportedOperationException("Cannot change order of cards in a Deck");
	}
	/**
	 * Always throws <tt>UnsupportedOperationException</tt>.
	 * Cards cannot be removed from a Deck. A Deck's contents are unchangeable.
	 */
	@Override
	public Card remove(int arg0) {
		throw new UnsupportedOperationException("Cannot remove cards from a Deck");
	}
	
	public String toString(){
		String ret = "";		
		ret = deck.toString().replaceAll("[\\[|\\]]", "\\|").replaceAll(", ", "\\|,\\|");		
		return ret;		
	}

	@Override
	/**
	 * A Deck is considered equal if it contains the exact same cards and
	 * the exact same rank of the cards. The order of the cards within the deck
	 * is not relevant.
	 * 
	 * Also, there is no such thing as a "higher or lower" deck. The deck is either equal (returns 0) or not equal (returns 1).
	 * 
	 * @returns 0 if the decks are equal, 1 otherwise
	 */
	public int compareTo(Deck deck) {
		if(this.size() == deck.size()){
			if(!this.getWildCards().equals(deck.getWildCards())){
				return 1;
			}
			if(this.isAceLow() != deck.isAceLow())
				return 1;
			
			List<Card> curDeck = new ArrayList<Card>(this);
			List<Card> checkDeck = new ArrayList<Card>(deck);
			for(Card c : curDeck){
				if(!checkDeck.remove(c)){
					return 1;
				}
			}
			if(checkDeck.size() > 0)
				return 1;
			else
				return 0;
		}
		else{
			return 1;
		}
		 
	}

	/**
	 * An Implementation of the Iterator specific to a Deck of cards.
	 * 
	 * You cannot remove cards from a deck. This iterator also ensures the index of the Deck is maintained as you iterate through
	 * the cards. That way the Iterator can actually act as the linear and incremental progressor of the deck.
	 * 
	 * @author cstoss
	 *
	 */
	public class DeckIterator implements Iterator<Card>{
		private DeckIterator(){
			super();
		}

		/**
		 * Does the Deck have any more cards left.
		 * @return true if the {@link Deck.DeckIterator#next()} will return a valid Card in the Deck, false otherwise
		 */
		public boolean hasNext(){
			return (getIndex() < size());
		}
		
		/**
		 * Gets the next Card in the Deck.
		 * 
		 * @return the next Card in the Deck.
		 * @throws  NoSuchCardException if {@link #hasNext()} returns false.
		 */
		public Card next(){
			try{
				return get(index++);	
			}catch(IndexOutOfBoundsException iobe){
				throw new NoSuchCardException(iobe);
			}								
		}
		
		@Override
		/**
		 * Always throws <tt>UnsupportedOperationException</tt>.
		 * Cards cannot be removed from a Deck. A Deck's contents are unchangeable.
		 */
		public void remove() {
			throw new UnsupportedOperationException("Cannot remove cards from a Deck");
		}
	}
	/**
	 * Decks cannot be sorted. Decks are an unordered array of Cards to be used during game play.
	 * <br>
	 * However, It may be necessary to know the order of the rank of cards as defined by the individual Deck.
	 * For example taking into account Wild cards.<br>
	 * This can be used like this:
	 * <pre>
	 * 		Comparator comparator = deck.getCardComparator();
	 * 		List list = new ArrayList(deck);
	 * 		Collections.sort(list, comparator);
	 * </pre>
	 *
	 * <br>
	 * This will order the List list in the ranked order based on the definition of the Deck deck.
	 *  
	 * @author cstoss
	 *
	 */
	 public class CardRankValueComparator implements Comparator<Card>{
		private Deck deck;
		protected CardRankValueComparator(Deck deck){
			this.deck = deck;
		}

		@Override
		public int compare(Card cardOne, Card cardTwo) {
			if(!deck.contains(cardOne)){
				throw new NoSuchCardException(cardOne + " does not exist in Deck");
			}
			if(!deck.contains(cardTwo)){
				throw new NoSuchCardException(cardTwo + " does not exist in Deck");
			}
			
			if(cardOne == null || cardTwo == null){
				IllegalActionException iae = new IllegalActionException("Cannot compare a null Card");
				iae.setCard(null);
				throw iae;
			}			
			if(cardOne.equals(cardTwo))
				return 0;
			else if(deck.getWildCards().containsKey(cardOne)){
				if(deck.getWildCards().containsKey(cardTwo))
					return deck.getWildCards().get(cardTwo).compareTo(deck.getWildCards().get(cardOne));
				else
					return 1;		
			}
			else if(deck.getWildCards().containsKey(cardTwo)){
				return -1;
			}
				
			CardValue firstCardValue =  cardOne.getCardValue();
			CardValue secondCardValue =  cardTwo.getCardValue();

			if(firstCardValue.equals(secondCardValue))
				return 0;			
			else if(firstCardValue.equals(CardValue.ACE))
				return deck.isAceLow() ? -1 : 1;
			else if(secondCardValue.equals(CardValue.ACE))
				return deck.isAceLow() ? 1 : -1;
			else
				return firstCardValue.compareTo(secondCardValue);
		}	
	}
}

