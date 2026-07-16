import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class WebFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private JScrollPane scrollPane;
    private JPanel panel;
    private JButton singleThread;
    private JButton concurrent;
    private JButton stop;
    private JLabel running;
    private JLabel completed;
    private JLabel elapsed;
    private JTextField textField;
    private JProgressBar progressBar;

    private AtomicInteger runningCount = new AtomicInteger(0);
    private AtomicInteger completedCount = new AtomicInteger(0);

    private LauncherThread launcher;
    private WebWorker[] workers;
    private Semaphore semaphore;
    private long startTime;


    public WebFrame() {
        model = new DefaultTableModel(new String[] {"url", "status"}, 0);
        table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(600,300));

        panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(scrollPane);

        singleThread = new JButton("Single Thread Fetch");
        concurrent = new JButton("Concurrent Fetch");
        stop = new JButton("Stop");

        singleThread.addActionListener(e -> {
            startFetch(1);
        });

        stop.addActionListener(e -> {
            synchronized (WebFrame.this) {
                launcher.interrupt();

                for (WebWorker worker : workers) {
                    if (worker != null) {
                        worker.interrupt();
                    }
                }
            }
        });

        concurrent.addActionListener(e -> {
            startFetch(Integer.parseInt(textField.getText()));
        });

        running  = new JLabel("Running: 0");
        completed = new JLabel("Completed: 0");
        elapsed = new JLabel("Elapsed:");

        textField = new JTextField("4");
        textField.setMaximumSize(new Dimension(50, 20));

        progressBar = new JProgressBar();

        loadURLs();
        panel.add(singleThread);
        singleThread.setEnabled(true);
        panel.add(concurrent);
        concurrent.setEnabled(true);
        panel.add(textField);
        panel.add(running);
        panel.add(completed);
        panel.add(elapsed);
        panel.add(progressBar);
        panel.add(Box.createRigidArea(new Dimension(0,10)));
        panel.add(stop);
        stop.setEnabled(false);

        this.setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
        this.add(panel);
        this.pack();
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    private class LauncherThread extends Thread {
        private LauncherThread(int maxConcurrent) {
            WebFrame.this.semaphore = new Semaphore(maxConcurrent);
        }

        @Override
        public void run() {
            incrementRunning();
            int totalURLs = model.getRowCount();
            workers = new WebWorker[totalURLs];
            for(int i = 0; i < totalURLs; i++) {
                String url = (String) model.getValueAt(i, 0);
                try {
                    semaphore.acquire();
                } catch (InterruptedException e) {
                    break;
                }
                synchronized (WebFrame.this) {
                    workers[i] = new WebWorker(url, i, WebFrame.this);
                    workers[i].start();
                }
            }

            decrementRunning();
        }
    }

    private void loadURLs() {
        try (BufferedReader reader = new BufferedReader(new FileReader("links.txt"))) {
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                model.addRow(new Object[]{line, ""});
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void incrementRunning() {
        int value = runningCount.incrementAndGet();
        SwingUtilities.invokeLater(()-> running.setText("Running: " + value));
    }

    public void decrementRunning() {
        int value = runningCount.decrementAndGet();
        SwingUtilities.invokeLater(()-> running.setText("Running: " + value));
        if (value == 0) {
            reset();
        }
    }

    private void reset() {
        long elaps = System.currentTimeMillis() - startTime;
        SwingUtilities.invokeLater(() -> {
            singleThread.setEnabled(true);
            concurrent.setEnabled(true);
            stop.setEnabled(false);
            progressBar.setValue(0);
            elapsed.setText("Elapsed: " + elaps/1000.0);
        });
    }

    public void incrementCompleted() {
        int value = completedCount.incrementAndGet();
        SwingUtilities.invokeLater(()-> {
            completed.setText("Completed: " + value);
            progressBar.setValue(value);
        });
    }

    public void workerDone() {
        semaphore.release();
        decrementRunning();
        incrementCompleted();
    }

    public void setStatus(int row, String status) {
        SwingUtilities.invokeLater(()-> {
            model.setValueAt(status, row, 1);
        });
    }

    private void resetStatus() {
        for (int i = 0; i < model.getRowCount(); i++) {
            model.setValueAt("", i, 1);
        }
    }

    private void startFetch(int maxConcurrent) {
        resetStatus();
        singleThread.setEnabled(false);
        concurrent.setEnabled(false);
        stop.setEnabled(true);
        progressBar.setMaximum(model.getRowCount());

        runningCount.set(0);
        completedCount.set(0);

        progressBar.setValue(0);
        running.setText("Running: 0");
        completed.setText("Completed: 0");

        launcher = new LauncherThread(maxConcurrent);
        startTime = System.currentTimeMillis();
        launcher.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WebFrame::new);
    }
}
