// Bank.java

/*
 Concurrent bank transaction processor backed by a worker queue.
*/

import java.io.*;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class Bank {
	public static final int ACCOUNTS = 20;

	private final ArrayBlockingQueue<Transaction> queue;
	private final CountDownLatch latchEnd;
	private final Transaction nullTrans = new Transaction(-1, 0, 0);
	private final Account[] accounts;

	public Bank(int numWorkers) {
		this.queue = new ArrayBlockingQueue<>(100);
		this.latchEnd = new CountDownLatch(numWorkers);
		this.accounts = new Account[ACCOUNTS];
		for (int i = 0; i < ACCOUNTS; i++) {
			accounts[i] = new Account(this, i, 1000);
		}
	}

	private class Worker extends Thread {
		@Override
		public void run() {
			while (true) {
				try {
					Transaction curr = queue.take();
					if (curr == nullTrans) break;  // identity check
					accounts[curr.from].withdraw(curr.amount);
					accounts[curr.to].deposit(curr.amount);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					break;
				}
			}
			latchEnd.countDown();
		}
	}

	
	/*
	 Reads transaction records from a file and queues them for processing.
	 */
	public void readFile(String file) {
			try {
			BufferedReader reader = new BufferedReader(new FileReader(file));
			
			// Use stream tokenizer to get successive words from file
			StreamTokenizer tokenizer = new StreamTokenizer(reader);
			
			while (true) {
				int read = tokenizer.nextToken();
				if (read == StreamTokenizer.TT_EOF) break;  // detect EOF
				int from = (int)tokenizer.nval;
				
				tokenizer.nextToken();
				int to = (int)tokenizer.nval;
				
				tokenizer.nextToken();
				int amount = (int)tokenizer.nval;
				
				Transaction trans = new Transaction(from, to, amount);
				queue.put(trans);
			}
		}
		catch (Exception e) {
			e.printStackTrace();
			System.exit(1);
		}
	}

	public void processFile(String file, int numWorkers) throws InterruptedException {
		for (int i = 0; i < numWorkers; i++) new Worker().start();
		readFile(file);
		for (int i = 0; i < numWorkers; i++) queue.put(nullTrans);
		latchEnd.await();
	}

	public void printSummary() {
		for (Account account : accounts) account.printDetails();
	}

	public static void main(String[] args) throws InterruptedException {
		if (args.length == 0) { System.out.println("Args: transaction-file [num-workers [limit]]"); System.exit(1); }
		String file = args[0];
		int numWorkers = args.length >= 2 ? Integer.parseInt(args[1]) : 1;

		Bank bank = new Bank(numWorkers);
		bank.processFile(file, numWorkers);
		bank.printSummary();
	}
}

