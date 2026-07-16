// Cracker.java
/*
 Generates and searches SHA hashes for short strings in parallel.
*/

import java.security.*;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

public class Cracker {
	public static final char[] CHARS = "abcdefghijklmnopqrstuvwxyz0123456789.,-!".toCharArray();


	/*
	 Converts a byte array to a lowercase hexadecimal string.
	*/
	public static String hexToString(byte[] bytes) {
		StringBuffer buff = new StringBuffer();
		for (int i=0; i<bytes.length; i++) {
			int val = bytes[i];
			val = val & 0xff;  // remove higher bits, sign
			if (val<16) buff.append('0'); // leading 0
			buff.append(Integer.toString(val, 16));
		}
		return buff.toString();
	}

	/*
	 Converts a hexadecimal string to its raw byte representation.
	*/
	public static byte[] hexToArray(String hex) {
		byte[] result = new byte[hex.length()/2];
		for (int i=0; i<hex.length(); i+=2) {
			result[i/2] = (byte) Integer.parseInt(hex.substring(i, i+2), 16);
		}
		return result;
	}

	private static MessageDigest newDigest() {
		try {
			return MessageDigest.getInstance("SHA");
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA not available", e);
		}
	}

	private class Worker extends Thread {
		private final int start, end, maxLen;
		private final MessageDigest md;
		private final byte[] targetHash;
		private final CountDownLatch latch;

		private Worker(int start, int end, int maxLen, String target, CountDownLatch latch) {
			this.start = start;
			this.end = end;
			this.maxLen = maxLen;
			this.md = newDigest();
			this.targetHash = hexToArray(target);
			this.latch = latch;
		}

		private boolean check(String s) {
			return Arrays.equals(targetHash, md.digest(s.getBytes()));
		}

		private void search(StringBuilder sb) {
			String curr = sb.toString();
			if (check(curr)) System.out.println(curr);
			if (curr.length() == maxLen) return;

			for (char c : CHARS) {
				sb.append(c);
				search(sb);
				sb.deleteCharAt(sb.length() - 1);
			}
		}

		@Override
		public void run() {
			try {
				StringBuilder sb = new StringBuilder();
				for (int i = start; i < end; i++) {
					sb.append(CHARS[i]);
					search(sb);
					sb.deleteCharAt(0);
				}
			} finally {
				latch.countDown();
			}
		}
	}

	private static void generation(String password) {
		System.out.println(hexToString(newDigest().digest(password.getBytes())));
	}

	private void cracker(String target, int maxLen, int numWorkers) throws InterruptedException {
		CountDownLatch latch = new CountDownLatch(numWorkers);
		int div = CHARS.length / numWorkers;

		for (int i = 0; i < numWorkers; i++) {
			int start = i * div;
			int end = (i == numWorkers - 1) ? CHARS.length : start + div;
			new Worker(start, end, maxLen, target, latch).start();
		}

		latch.await();
		System.out.println("all done");
	}

	public static void main(String[] args) throws InterruptedException {
		if (args.length == 0) {
			System.out.println("Args: target length [workers] or [password]");
			System.exit(1);
		}

		Cracker cracker = new Cracker();

		if (args.length == 1) {
			generation(args[0]);
		} else {
			String target = args[0];
			int maxLen = Integer.parseInt(args[1]);
			int numWorkers = args.length > 2 ? Integer.parseInt(args[2]) : 1;

			if (numWorkers > 40) {
				System.out.println("numWorkers can't be more than 40");
				System.exit(1);
			}

			cracker.cracker(target, maxLen, numWorkers);

			// a! 34800e15707fae815d7c90d49de44aca97e2d759
			// xyz 66b27417d37e024c46526c2f6d358a754fc552f3

		}
	}
}
