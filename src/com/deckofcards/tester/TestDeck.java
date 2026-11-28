package com.deckofcards.tester;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import com.deckofcards.*;
import com.deckofcards.Card.CardSuit;
import com.deckofcards.Card.CardValue;
import com.deckofcards.Deck.DeckIterator;
import com.deckofcards.Game.Hand;

import com.deckofcards.exception.DeckIndexOutOfBoundsException;

public class TestDeck {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		Deck deck = new Deck(1);

		deck.shuffle();
		deck.addWildCards(2, new Card(CardValue.JACK, CardSuit.HEART));
		deck.addWildCards(3, new Card(CardValue.JACK, CardSuit.SPADE));
		
		
		List<Card> list = new ArrayList<Card>(deck);
		Collections.sort(list, deck.getCardComparator());
		for(Card c : list){
			System.out.print(c + " ");
		}
		deck.shuffle();
		System.out.println("");
		deck.addWildCards(1, new Card(CardValue.FOUR, CardSuit.CLUBS));
		Collections.sort(list, deck.getCardComparator());
		
		Comparator comp = deck.getCardComparator();
		for(Card c : list){
			System.out.print(c + " ");
		}
	}

}
