import cv2
import numpy as np
import matplotlib.pyplot as plt



# image = cv2.imread("./image_reduced.png",cv2.IMREAD_GRAYSCALE)
# image = cv2.imread("./image.png",cv2.IMREAD_GRAYSCALE)
image = cv2.imread("./IMG-20250724-WA0012.jpg",cv2.IMREAD_GRAYSCALE)
# image = cv2.imread("./testpictures/IMG-20250812-WA0068.jpg",cv2.IMREAD_GRAYSCALE)

blurimage = cv2.GaussianBlur(image,(19,19),2.3)
# plt.imshow(blurimage)
# plt.show()
circles = cv2.HoughCircles(blurimage,cv2.HOUGH_GRADIENT,1.4,15,None,75,75,20,150)

if(circles is not None and len(circles[0,:])>0):
    circles = np.uint16(np.around(circles))
    for i in circles[0,:]:
        # draw the outer circle
        cv2.circle(image,(i[0],i[1]),i[2],(255,255,0),5)
        # draw the center of the circle
        cv2.circle(image,(i[0],i[1]),2,(0,0,255),5)

plt.imshow(image)
plt.show()

# cv2.waitKey(0)
# cv2.destroyAllWindows()