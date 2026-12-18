# How to add a root certificate to the MacOS cacerts keystore

## Getting the PEM file
To get the pem file, you can use Chrome to download the certificate. Go to the
website in question and click on the settings icon next to the URL. Click on 
"Connection is secure". Click on "Certificate Details". Click on the "Details" 
tab then click the "Export..." button to save the file as a PEM file. Use the 
file path to the PEM file in the command below.

## Adding the PEM file to the cacerts keystore
The certificate chain must be added to the Java cacerts keystore. Use the 
file path to the PEM file in the command below.

```
sudo keytool -importcert -trustcacerts -noprompt -alias acromere.com -file ~/Downloads/www.acromere.com.pem -keystore cacerts -storepass changeit
```