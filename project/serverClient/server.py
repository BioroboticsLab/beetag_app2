from pipeline import Pipeline
from pipeline.objects import Filename, Positions, IDs, Orientations, Image
from pipeline.pipeline import get_auto_config
from fastapi import FastAPI, Form, Body, File, UploadFile, HTTPException
from typing import Annotated 
# import numpy as np
# import os 
import cv2 
from pydantic import BaseModel
# import base64
import matplotlib.pyplot as plt

##yolov8 imports
from inference import get_model
import supervision as sv




# class Tag(BaseModel):
#     tagId : str
#     position : dict
#     orientation : float


#     def __init__(self, id, pos, ori):
#         self.tagId = id
#         self.position = {'xPos' : int(round(pos[0])), 'yPos' : int(round(pos[1]))}
#         self.orientation = ori[0]


def returnID(id):
    id = [str(int(round(x))) for x in id ]
    return ''.join(id)


def scaleImage(image : cv2.typing.MatLike):
    print("Starting scaleImage --")
    print(f"Image shape {image.shape}")
    results = model.infer(image)[0]
    results = sv.Detections.from_inference(results)
    res = []

    for i in range(len(results.xyxy)):
        if(results.data["class_name"][i][:3] == "Bee"):
            res.append([results.xyxy[i],results.confidence[i]])

    #no bees found ?
    if(len(res) == 0): 
        print("no bees have been found")
        return image
    

    ## Sort by confidence score
    # res.sort(key=lambda a,b : 1 if a[1] >= b[1] else -1,reverse=True)
    res.sort(key=lambda resObject: resObject[1])
    res = [x[0] for x in res]

    print(f"{len(res)} bee positions have been found")

    ## find the most usefull find to adjust scale
    ## find minimum between width and height
    res = [min(abs(x[0]-x[2]),abs(x[1]-x[3])) for x in res]
    print(f"Beesizes : {res}")
    print("rescaling")
    #for now take best confidence score and scale picture 
    scale = 94/res[0]
    print(f"Scale : {scale}")
    image = cv2.resize(image,None,fx=scale,fy=scale, interpolation=cv2.INTER_LINEAR)
    print(f"Image Shape after rescale {image.shape}")
    print("Finish scaleImage --")
    return image



app = FastAPI()
filename = "cam-5_20240822T161226.515229.618Z--20240822T161726.452706.198Z.jpg"

pipeline = Pipeline([Filename],[Positions, Orientations, IDs],**get_auto_config())
model = get_model(model_id="bee-qocmd/1")


@app.post("/decode")
async def decode(file : UploadFile):
    print("Starting Decode -- ")
    try:
        with open(filename,"wb") as f:
            print("Starting open/writing to file")
            f.write(file.file.read())
            f.close()
            file.close()
    except Exception as e:
        print("Something went wrong during opening/reading the file",e)
        raise HTTPException(500, "Something went wrong during opening/reading the file")
    


    image = cv2.imread(filename)
    image = scaleImage(image)

    print("Converting to grayscale --")
    image = cv2.cvtColor(image,cv2.COLOR_RGB2GRAY)
    cv2.imwrite(filename,image)





    print("Starting pipeline --")
    results = None
    try:
        results = pipeline([filename])
    except Exception as e:
        print("pipeline failed : ",e)
        raise HTTPException(500,"Error while running the pipeline")



    n = len(results[IDs])
    response = {'nTags':n, 'tags':[{'id': returnID(results[IDs][i]), 'position' : {'xPos': int(round(results[Positions][i,1])), 'yPos' : int(round(results[Positions][i,0]))}, 'orientation' : str(results[Orientations][i][0])} for i in range(n)]}
    


    # response['tags'] = [Tag(returnID(results[IDs][i]),results[Positions][i],results[Orientations][i]) for i in range(n)]
    fig, ax = plt.subplots(figsize=(25, 10))
    ax.imshow(image,cmap='gray')
    plt.scatter([x['position']['xPos'] for x in response['tags']], [y['position']['yPos'] for y in response['tags']], s=10, c='red', marker='o',alpha=0.3)
    plt.show()



    print(f"response: \n Tags : {response['nTags']} \n", *[f"{resp} \n" for resp in response['tags']])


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
 



