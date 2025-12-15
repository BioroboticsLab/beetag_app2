import cv2
import numpy as np
import matplotlib.pyplot as plt



# image = cv2.imread("./image_reduced.png",cv2.IMREAD_GRAYSCALE)
# image = cv2.imread("./image.png",cv2.IMREAD_GRAYSCALE)
# image = cv2.imread("./IMG-20250724-WA0012.jpg",cv2.IMREAD_GRAYSCALE)
# image = cv2.imread("./testpictures/IMG-20250812-WA0068.jpg",cv2.IMREAD_GRAYSCALE)

with_one = 0
lst = []
amount = 12

for i in range(1,amount):
    image_original = cv2.imread(f"../testPictures/test_bucket/scaled_800/{i}.jpg")
    image = cv2.cvtColor(image_original,cv2.COLOR_RGB2GRAY)
    blurImage = cv2.GaussianBlur(image,(5,5),1)
    # blurImage = cv2.medianBlur(image,7)
    circles = cv2.HoughCircles(blurImage,cv2.HOUGH_GRADIENT,1.3,100,None,370,30,5,60)
    

    if(circles is not None and len(circles[0,:])>0):
        nres = len(circles[0,:])
        lst.append([nres,[]])
        if (nres == 1):
            with_one += 1
        circles = np.uint16(np.around(circles))
        for j in circles[0,:]:
            # draw the outer circle
            cv2.circle(image_original,(j[0],j[1]),j[2],(0,255,255),4)
            # draw the center of the circle
            cv2.circle(image_original,(j[0],j[1]),2,(0,0,255),3)
            lst[i-1][1].append(j[2])
    else: 
        lst.append([0])
    # cv2.imwrite(f"../testPictures/results_blurred/{i}.jpg",blurImage)
    cv2.imwrite(f"../testPictures/results_painted/{i}.jpg",image_original)
    


for i in range(1,amount):
    print(f"{i} : {lst[i-1]}")
print(f"total : 35 \n with_one : {with_one} \n% : {with_one/35}")