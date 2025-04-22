from pipeline import Pipeline
from pipeline.objects import Filename, Positions, IDs, Orientations, Image
from pipeline.pipeline import get_auto_config
from fastapi import FastAPI, Form, Body, File, UploadFile
from typing import Annotated 
# import os 
import cv2 
from pydantic import BaseModel
import base64




class Tag(BaseModel):
    tagId : str
    position : dict
    orientation : float


    def __init__(self, id, pos, ori):
        self.tagId = id
        self.position = {'xPos' : int(round(pos[0])), 'yPos' : int(round(pos[1]))}
        self.orientation = ori[0]


def returnID(id):
    id = [str(int(round(x))) for x in id ]
    return ''.join(id)



app = FastAPI()
filename = "cam-5_20240822T161226.515229.618Z--20240822T161726.452706.198Z.jpg"

pipeline = Pipeline([Filename],[Positions, Orientations, IDs],**get_auto_config())


@app.post("/decode")
async def decode(file : UploadFile):
    print("Decoding initiated -- ")
    try:
        with open(filename) as f:
            await f.write(file.read())
            f.close()
    except Exception as e:
        print(e)
    results = pipeline([filename])

    n = len(results[IDs])

    response = {'nTags':n }

    response['tags'] = [{'id': returnID(results[IDs][i]), 'position' : {'xPos': int(round(results[Positions][i,0])), 'yPos' : int(round(results[Positions][i,1]))}, 'orientation' : str(results[Orientations][i][0])} for i in range(n)]
    
    
    # response['tags'] = [Tag(returnID(results[IDs][i]),results[Positions][i],results[Orientations][i]) for i in range(n)]


    print('response:\n', response)

    await file.close()
    # f.close()
    # os.remove(filename)

    return response




#hochladen von dateien in b64


# @app.post("/upload")
# def upload(filename: str = Form(), filedata: str = Form()):
#     image_as_bytes = str.encode(filedata)  # convert string to bytes
#     img_recovered = base64.b64decode(image_as_bytes)  # decode base64string
#     try:
#         with open("uploaded_" + filename, "wb") as f:
#             f.write(img_recovered)

#     except Exception:
#         return {"message": "There was an error uploading the file"}
    
#     image = cv2.imread("uploaded_" + filename, cv2.COLOR_RGB2GRAY)
#     pipeline = Pipeline([Image],[Positions, Orientations, IDs],**get_auto_config())
#     results = pipeline([image[:,:,0]])
#     # return results 
#     print(results)

    
#     return {} 
 



