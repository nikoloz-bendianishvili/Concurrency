// Account.java

/*
 Thread-safe account model that tracks balance changes and transaction volume.
*/
public class Account {
	private final int id;
	private int balance;
	private int transactions;
	
	private Bank bank;
	
	public Account(Bank bank, int id, int balance) {
		this.bank = bank;
		this.id = id;
		this.balance = balance;
		transactions = 0;
	}

	public synchronized void withdraw(int amount) {
		balance -= amount;
		transactions++;
	}

	public synchronized void deposit(int amount) {
		balance += amount;
		transactions++;
	}

	public void printDetails() {
		System.out.println("acct:" + id + " bal:" + balance + " trans:" + transactions);
	}
}
