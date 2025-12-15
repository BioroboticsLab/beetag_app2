import base64
import requests
filename = "beetag_app.jpg"
url = 'http://127.0.0.1:8000/'
    



# # upload bas64 
# with open(filename, "rb") as image_file:
#     encoded_string = base64.b64encode(image_file.read())
# payload ={"filename": filename, "filedata": encoded_string}
# resp = requests.post(url=url+'upload', data=payload)



# decode 
payload=None
try:
    with open(filename, 'rb') as image_file:
        files = {'file': image_file.read()}
except Exception:
    print("No file!!")

response = requests.post(url="http://127.0.0.1:8000/decode", files=files)
print(response.text)

