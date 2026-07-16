// JCount.java

/*
 Swing component that runs a cancellable background counter.
*/

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class JCount extends JPanel {

	private JTextField textField;
	private JLabel countLabel;
	private JButton startButton;
	private JButton stopButton;
	private Worker worker;

	public JCount() {
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		this.textField = new JTextField("1000000");
		this.countLabel = new JLabel("0");
		this.startButton = new JButton("Start");
		this.stopButton = new JButton("Stop");

		add(textField);
		add(countLabel);
		add(startButton);
		add(stopButton);
		add(Box.createRigidArea(new Dimension(0, 40)));

		startButton.addActionListener(e -> {
			if(worker != null && worker.isAlive()) {
				worker.interrupt();
			}

			countLabel.setText("0");
			int maxCount = Integer.parseInt(textField.getText());
			worker = new Worker(maxCount);
			worker.start();
		});

		stopButton.addActionListener(e -> {
			if(worker != null && worker.isAlive()) {
				worker.interrupt();
			}
		});
	}

	private class Worker extends Thread {
		private final int maxCount;
		private int count;

		private Worker(int maxCount) {
			this.maxCount = maxCount;
			this.count = 0;
		}

		@Override
		public void run() {
			while(count <= maxCount) {
				if(isInterrupted()) {
					return;
				}

				if(count % 10000 == 0) {
					int currCount = count;
                    try {
                        sleep(100);
                    } catch (InterruptedException e) {
                        return;
                    }

					SwingUtilities.invokeLater(new Runnable() {
						@Override
						public void run() {
							countLabel.setText(String.valueOf(currCount));
						}
					});
                }

				count++;
			}
		}
	}

	private static void createAndShowGUI() {
		JFrame frame = new JFrame("The Count");
		frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS));

		frame.add(new JCount());
		frame.add(new JCount());
		frame.add(new JCount());
		frame.add(new JCount());

		frame.pack();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
	}

	
	static public void main(String[] args)  {
		SwingUtilities.invokeLater(()-> {
			createAndShowGUI();
		});
	}
}

