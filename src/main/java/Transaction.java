// Transaction.java
/*
 Immutable transaction record used by the bank processor.
*/
public class Transaction {
	public final int from;
	public final int to;
	public final int amount;
	
   	public Transaction(int from, int to, int amount) {
		this.from = from;
		this.to = to;
		this.amount = amount;
	}

	@Override
	public String toString() {
		return("from:" + from + " to:" + to + " amt:" + amount);
	}
}
