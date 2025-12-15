import cv2 as cv


image = cv.imread("image_reduced.png",cv.IMREAD_GRAYSCALE)
image = cv.medianBlur(image,7)
edges = cv.Canny(image,100,500)

cv.imshow("edges",edges)
cv.waitKey(0)
