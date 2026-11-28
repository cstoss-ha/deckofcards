package com.deckofcards;


public class Card{
	private CardValue cardValue;
	private CardSuit cardSuit;
	private boolean inDeck;
	
	public Card(CardValue cardValue, CardSuit cardSuit){
		this.cardSuit = cardSuit;
		this.cardValue = cardValue;
		this.inDeck = false;
	}
	protected Card(CardValue cardValue, CardSuit cardSuit, boolean inDeck){
		this.cardSuit = cardSuit;
		this.cardValue = cardValue;
		this.inDeck = inDeck;
	}
	protected Card(CardValue cardValue, boolean inDeck){
		this.cardValue = cardValue;
		this.inDeck = inDeck;
	}
	public Card(CardValue cardValue){
		this.cardValue = cardValue;
		this.inDeck = false;
	}	
	
	public String toString(){
		return cardValue.getValue()+ (cardValue.requiresSuit() ? cardSuit.getShortSuitName() : "");
	}
	

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result
				+ ((cardSuit == null) ? 0 : cardSuit.hashCode());
		result = prime * result
				+ ((cardValue == null) ? 0 : cardValue.hashCode());
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Card other = (Card) obj;
		if (cardSuit != other.cardSuit)
			return false;
		if (cardValue != other.cardValue)
			return false;
		return true;
	}
	/**
	 * @return the cardValue
	 */
	public CardValue getCardValue() {
		return cardValue;
	}

	/**
	 * @return the cardSuit
	 */
	public CardSuit getCardSuit() {
		return cardSuit;
	}

	public boolean isInDeck() {
		return inDeck;
	}

	public enum CardValue{	
		TWO(2),
		THREE(3),
		FOUR(4),
		FIVE(5),
		SIX(6),
		SEVEN(7),
		EIGHT(8),
		NINE(9),
		TEN(10),
		JACK("J"),
		QUEEN("Q"),
		KING("K"),
		ACE("A"),
		JOKER("*", false);
		
		private String value;
		private boolean requiresSuit;
		
		CardValue(int value){
			this.value = ""+value;
			this.requiresSuit = true;
		}
		CardValue(String value){
			this.value = value;
			this.requiresSuit = true;
		}
		CardValue(String value, boolean requiresSuit){
			this.value = value;
			this.requiresSuit = requiresSuit;
		}
		public String getValue(){
			return value;
		}
		public boolean requiresSuit() {
			return requiresSuit;
		}
		
	}

	public enum CardSuit{
		SPADE("Spades", "S"),
		HEART("Hearts", "H"),
		CLUBS("Clubs", "C"),
		DIAMOND("Diamonds", "D");
		
		private String longSuitName;
		private String shortSuitName;
		
		CardSuit(String longSuitName, String shortSuiteName, char suitPicture ){
			
		}
		CardSuit(String longSuitName, String shortSuitName ){
			this.longSuitName = longSuitName;
			this.shortSuitName = shortSuitName;
		}
		public String getShortSuitName(){
			return shortSuitName;
		}
		public String getLongSuitName(){
			return longSuitName;
		}

	}
}
