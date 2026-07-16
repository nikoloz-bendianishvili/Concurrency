import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class WebWorker extends Thread {
    private String url;
    private int rowIndex;
    private WebFrame webFrame;
    private long startTime;


    public WebWorker(String url, int rowIndex, WebFrame webFrame) {
        this.url = url;
        this.rowIndex = rowIndex;
        this.webFrame = webFrame;
    }

    @Override
    public void run() {
        webFrame.incrementRunning();
        download();
        webFrame.workerDone();
    }

  // Performs the blocking network fetch for one table row.
 	private void download() {
		InputStream input = null;
		StringBuilder contents = null;
		try {
            startTime = System.currentTimeMillis();
			URL url = new URL(this.url);
			URLConnection connection = url.openConnection();

			// Set connect() to throw an IOException
			// if connection does not succeed in this many msecs.
			connection.setConnectTimeout(5000);

			connection.connect();
			input = connection.getInputStream();

			BufferedReader reader  = new BufferedReader(new InputStreamReader(input));

			char[] array = new char[1000];
			int len;
			contents = new StringBuilder(1000);
			while ((len = reader.read(array, 0, array.length)) > 0) {
				contents.append(array, 0, len);
                if (Thread.currentThread().isInterrupted()) {
                    webFrame.setStatus(rowIndex, "interrupted");
                    return;
                }
				Thread.sleep(100);
			}

            long elapsed = System.currentTimeMillis() - startTime;
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            int size = contents.length();
            String status = time + "  " + elapsed + "ms  " + size + " bytes";
            webFrame.setStatus(rowIndex, status);
		}
		// Otherwise control jumps to a catch...
		catch(MalformedURLException ignored) {
            webFrame.setStatus(rowIndex, "err");
        }
		catch(InterruptedException exception) {
            webFrame.setStatus(rowIndex, "interrupted");
		}
		catch(IOException ignored) {
            webFrame.setStatus(rowIndex, "err");
        }
		finally {
			try{
				if (input != null) input.close();
			}
			catch(IOException ignored) {
                webFrame.setStatus(rowIndex, "err");
            }
		}

	
    }
}
