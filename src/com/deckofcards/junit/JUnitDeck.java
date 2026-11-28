package com.deckofcards.junit;


import java.util.EnumMap;
import java.util.NoSuchElementException;

import junit.framework.TestCase;
import junit.framework.TestSuite;
import junit.textui.TestRunner;

import org.junit.Before;

import com.deckofcards.Card;
import com.deckofcards.Card.CardSuit;
import com.deckofcards.Card.CardValue;
import com.deckofcards.Deck;
import com.deckofcards.Deck.DeckIterator;
import com.deckofcards.exception.IllegalActionException;

public class JUnitDeck extends TestCase{
	private Deck regular;
	private Deck euchre;
	private Deck sixDeckShoe;
	private CardValue[] euchreRemove = new CardValue[]{CardValue.TWO,CardValue.THREE, CardValue.FOUR, CardValue.FIVE, CardValue.SIX, CardValue.SEVEN, CardValue.EIGHT};
	
	@Before
	public void setUp() throws Exception {
		regular = new Deck();
		euchre = new Deck(1, false, 0,euchreRemove , CardSuit.values());
		sixDeckShoe = new Deck(6, true, 2);
		regular.shuffle();
		euchre.shuffle();
		sixDeckShoe.shuffle();
	}
	
	public void testSize(){
		assertEquals(regular.size(), 4);
		assertEquals(euchre.size(), regular.size() - (euchreRemove.length* CardSuit.values().length));
		assertEquals(sixDeckShoe.size(), ((52*6)+2));
	}
	
	public void testContains(){
		for(CardValue cv : CardValue.values()){
			for(CardSuit cs : CardSuit.values()){
				if(!CardValue.JOKER.equals(cv))
					assertTrue(regular.contains(new Card(cv, cs)));
				else
					assertFalse(regular.contains(new Card(cv)));
			}
		}
		for(CardValue cv : euchreRemove){
			for(CardSuit cs : CardSuit.values()){
				assertFalse(euchre.contains(new Card(cv, cs)));
			}
		}
		
		assertTrue(sixDeckShoe.indexOf(new Card(CardValue.ACE, CardSuit.SPADE)) != sixDeckShoe.lastIndexOf(new Card(CardValue.ACE, CardSuit.SPADE)));
	}
	
	public void testRegularIteration(){
		boolean noException = true;
		try{
			regular.add(new Card(CardValue.JOKER));
		}catch(UnsupportedOperationException uoe){
			noException = false;
		}finally{
			assertFalse(noException);
		}
		
		noException = true;
		try{
			regular.remove(new Card(CardValue.ACE, CardSuit.CLUBS));
		}catch(UnsupportedOperationException uoe){
			noException = false;
		}finally{
			assertFalse(noException);
		}		
		
		DeckIterator di = regular.iterator();
		for(int i= 0;i<regular.size();i++){
			Card firstCard = regular.get(i);			
			assertNotNull(di.next());
			assertTrue(regular.contains(firstCard));
			assertFalse(regular.isRemaining(firstCard));
			assertEquals(regular.getIndex(), i+1);
			assertEquals(regular.cardsLeft(),regular.size()-(i+1));
			assertEquals(i, regular.indexOf(firstCard));
			assertEquals(regular.indexOf(firstCard), regular.lastIndexOf(firstCard));			
		}
		noException = true;
		try{
			di.next();
		}catch(NoSuchElementException iae){
			noException = false;
		}finally{
			assertFalse(noException);
		}	
	}

	public void testSixDeckIteration(){
		EnumMap<CardValue, Integer> em = new EnumMap<CardValue, Integer>(CardValue.class);
		em.put(CardValue.ACE, 0);
		em.put(CardValue.TWO, 0);
		em.put(CardValue.THREE, 0);
		em.put(CardValue.FOUR, 0);
		em.put(CardValue.FIVE, 0);
		em.put(CardValue.SIX, 0);
		em.put(CardValue.SEVEN, 0);
		em.put(CardValue.EIGHT, 0);
		em.put(CardValue.NINE, 0);
		em.put(CardValue.TEN, 0);
		em.put(CardValue.JACK, 0);
		em.put(CardValue.QUEEN, 0);
		em.put(CardValue.KING, 0);
		em.put(CardValue.JOKER, 0);
		
		DeckIterator di = sixDeckShoe.iterator();
		for(int i= 0;i<sixDeckShoe.size();i++){
			Card firstCard = sixDeckShoe.get(i);			
			assertNotNull(di.next());
			assertTrue(sixDeckShoe.contains(firstCard));
			assertEquals(sixDeckShoe.getIndex(), i+1);
			assertEquals(sixDeckShoe.cardsLeft(),sixDeckShoe.size()-(i+1));
			assertFalse(sixDeckShoe.indexOf(firstCard) == sixDeckShoe.lastIndexOf(firstCard));
			
			Integer numFound = em.get(firstCard.getCardValue());
			if(!firstCard.getCardValue().equals(CardValue.JOKER)){
				if(numFound == 0)
					assertEquals(i, sixDeckShoe.indexOf(firstCard));				
				else if(numFound == 23)
					assertEquals(i, sixDeckShoe.lastIndexOf(firstCard));					
				em.put(firstCard.getCardValue(), numFound+1);
			}
			else{
				em.put(CardValue.JOKER, (em.get(CardValue.JOKER))+1);
			}
		}

		for(CardValue cv : CardValue.values()){
			if(cv.equals(CardValue.JOKER))
				assertTrue(2 == em.get(CardValue.JOKER));
			else
				assertTrue(24 == em.get(cv));
		}
		
		
		boolean noException = true;
		try{
			di.next();
		}catch(NoSuchElementException iae){
			noException = false;
		}finally{
			assertFalse(noException);
		}	
	}
	
	public void testCuts(){
		assertNotNull(regular.doubleCut(5, 30));
		assertNotNull(regular.doubleCut(30, 5));
		assertNotNull(regular.doubleCut(26, 26));
		assertNotNull(regular.cut(12));
		
		boolean noException = true;
		try{
			regular.doubleCut(5, regular.size()+10);
		}catch(IllegalActionException iae){
			noException = false;
		}finally{
			assertFalse(noException);
		}
		
		noException = true;
		try{
			regular.doubleCut(0, 26);
		}catch(IllegalActionException iae){
			noException = false;
		}finally{
			assertFalse(noException);
		}
	}

	

	public static void main(String[] args) 
	{
		TestRunner.run(new TestSuite(JUnitDeck.class));
	}
}
