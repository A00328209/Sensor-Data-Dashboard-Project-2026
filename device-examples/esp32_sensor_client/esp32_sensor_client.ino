/*
 * Example ESP32 sketch for the Sensor Dashboard (Jira SDD-1).
 *
 * Connects to WiFi and sends a temperature reading every second to the
 * dashboard in the format:  DEVICE,SENSOR,VALUE,UNIT
 *                     e.g.  esp32-lab,temperature,21.37,C
 *
 * Set WIFI_SSID, WIFI_PASSWORD and DASHBOARD_IP (the IP address of the PC
 * running the dashboard) before uploading. Reads a TMP36 sensor on GPIO 34.
 */
#include <WiFi.h>

const char* WIFI_SSID     = "YOUR_WIFI_NAME";
const char* WIFI_PASSWORD = "YOUR_WIFI_PASSWORD";
const char* DASHBOARD_IP  = "192.168.1.100";
const int   DASHBOARD_PORT = 5050;

WiFiClient client;

void setup() {
  Serial.begin(115200);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }
}

void loop() {
  if (!client.connected()) {
    client.connect(DASHBOARD_IP, DASHBOARD_PORT);
    delay(1000);
    return;
  }

  // TMP36: 10 mV per degree C with a 500 mV offset
  float millivolts = analogRead(34) * (3300.0 / 4095.0);
  float temperatureC = (millivolts - 500.0) / 10.0;

  client.print("esp32-lab,temperature,");
  client.print(temperatureC, 2);
  client.println(",C");

  delay(1000);
}
