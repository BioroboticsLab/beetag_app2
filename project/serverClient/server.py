from pipeline import Pipeline
from pipeline.objects import Filename, Positions, IDs, Orientations, Image
from pipeline.pipeline import get_auto_config
from fastapi import FastAPI, Form, Body, File, UploadFile, HTTPException
from typing import Annotated 
# import os 
import cv2 
from pydantic import BaseModel
import base64
import matplotlib.pyplot as plt
import numpy as np
from bb_utils.ids import BeesbookID
from bb_binary import to_datetime
import datetime




# class Tag(BaseModel):
#     tagId : str
#     position : dict
#     orientation : float


#     def __init__(self, id, pos, ori):
#         self.tagId = id
#         self.position = {'xPos' : int(round(pos[0])), 'yPos' : int(round(pos[1]))}
#         self.orientation = ori[0]




#changed function based on bb_binary
def dt_to_str(dt):
    """Converts a UTC datetime object to a formatted string."""
    dt = to_datetime(dt)
    isoformat = "%Y%m%dT%H%M%S"  # kompaktes Format ohne Bindestriche oder Unterstriche
    dt_str = dt.strftime(isoformat)
    if dt.microsecond != 0:
        dt_str += ".{:06d}".format(dt.microsecond)
    if dt.tzinfo is not None and dt.utcoffset().total_seconds() == 0:
        return dt_str + "Z"
    else:
        raise Exception("Got a datetime object not in UTC. Always use UTC.")

def get_fname(camIdx, dt):
    """Generates a filename based on the camera ID and datetime."""
    dt = to_datetime(dt)
    return ("cam-{cam}_{ts}").format(cam=camIdx, ts=dt_to_str(dt))


def returnID(probabilities):
    # print(probabilities)
    bits = (np.array(probabilities) > 0.5).astype(int)
    return BeesbookID.from_bb_binary(bits).as_ferwar()


def houghScaleImage(image : cv2.typing.MatLike):
    print("Starting houghScaleImage --")
    print(f"Image shape {image.shape}")

    blurImage = cv2.GaussianBlur(image,(5,5),1)
    circles = cv2.HoughCircles(blurImage,cv2.HOUGH_GRADIENT,1.3,80,None,350,30,10,50)
    radi = []
    # extract the radius
    if(circles is not None and len(circles[0,:])>0):
        for i in circles[0,:]:
            radi.append(i[2])
        # remove duplicates / bucket all i
        radi = list(set(radi))
        buckets = [[x] for x in radi]
        for i in range(len(radi)):
            # bucket all indexes that are within a 5% deviation of each other. Erase all other
            buckets[i].append([radi[j] for j in range(len(radi)) if  0.95 < radi[i]/radi[j] and radi[i]/radi[j] < 1.05 and i!=j])
        buckets.sort(key=(lambda a : len(a[1])),reverse=True)
        print(buckets)
        for i in buckets:
            for j in i[1]:
                for k in buckets:
                    if(k[0] == j):
                        buckets.remove(k) ##can be done more efficient
                        break
    else:
        print("no circles found. Returning image.")
        return (image,1)

    radi = [x[0] for x in buckets]
    print(f"Best radii {radi}")



    #TODO: try to scan through all radii.

    # use best one


    scale = 32/(2*radi[0])
    print(f"Scale : {scale}")
    image = cv2.resize(image,None,fx=scale,fy=scale, interpolation=cv2.INTER_LINEAR)
    print(f"Image Shape after rescale {image.shape}")
    print("Finish houghScaleImage --")
    return (image,scale)






app = FastAPI()

pipeline = Pipeline([Image],[Positions, Orientations, IDs],**get_auto_config())
filetype = ".jpg"


@app.post("/decode/{scan}")
async def decode(file : UploadFile, scan : str):
    save = True if (scan == "save") else False
    print(f"Request received. Mode : {"savescan" if save else "nosavescan / autoscanfeature"}")
    
    if(save):
        filepath = "./recieved_pictures/"+get_fname(1,datetime.datetime.now(datetime.timezone.utc))
        filename = filepath+filetype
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
        print("Converting to grayscale --")
        image = cv2.imread(filename,cv2.IMREAD_GRAYSCALE)
    else:
        #autoscanfeature will not save pictures but read straight to ndarray
        image = cv2.imdecode(np.fromstring(file.file.read(),np.uint8),cv2.IMREAD_GRAYSCALE)
        file.close()



    image,scale = houghScaleImage(image)




    print("Starting pipeline --")
    results = None
    try:
        results = pipeline([image])
    except Exception as e:
        print("pipeline failed : ",e)
        raise HTTPException(500,"Error while running the pipeline")

    n = len(results[IDs])
    
    if(n==0 and save):
        cv2.imwrite(filename+f"_nodetect_scale_{scale}_shape_{image.shape}.jpg",np.zeros((1,1)))


    response = {'nTags':n, 'tags':[{'id': returnID(results[IDs][i]), 'position' : {'xPos': int(round(results[Positions][i,1]/scale)), 'yPos' : int(round(results[Positions][i,0]/scale))}, 'orientation' : str(results[Orientations][i][0])} for i in range(n)]}


    # next four lines for testing purpose only
    # fig, ax = plt.subplots(figsize=(25, 10))
    # ax.imshow(image,cmap='gray')
    # plt.scatter([x['position']['xPos']*scale for x in response['tags']], [y['position']['yPos']*scale for y in response['tags']], s=10, c='red', marker='o',alpha=0.3)
    # plt.show()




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
 



